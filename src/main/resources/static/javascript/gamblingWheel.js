const wheel = document.getElementById("wheel");
const spinForm = document.getElementById("spinForm");
const wagerInput = document.getElementById("wagerAmount");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const spinButton = spinForm.querySelector("button[type='submit']");
const spinResultDisplay = document.getElementById("spinResult");
const navbarPointDisplay = document.getElementById("navBarPointsDisplay");
const pointBalance = document.getElementById("pointBalance");
const ticketBalance = document.getElementById("ticketBalance");
const spinErrorDisplay = document.getElementById("spinErrorDisplay");
const JACKPOT_MAX = 1000000000;
const POINT_MAX = 1000000000;
const winSFX = document.getElementById("win-sfx");
const majorWinSFX = document.getElementById("major-win-sfx");
const loseSFX = document.getElementById("lose-sfx");
const spinSFX = document.getElementById("wheel-spin-sfx");

const NUM_OF_SEGMENTS = 30;
const SEGMENT_ANGLE = 360 / NUM_OF_SEGMENTS;
// the least number of turns the wheel will make
const BASE_NUM_OF_TURNS = 6;
const SPIN_DURATION = 5;

let isSpinning = false;
// the current rotation of the wheel
let currentRotation = 0;
let preSpinTween = null;
let sfxType = null; // track which sound to play

/**
 * This function makes the wheel spin endlessly while it waits for the spin result response from the server
 * in case anyone is confused, tween is gsap's term for animation
 */
function startPreSpinTween() {
    preSpinTween = gsap.to(wheel, {
        rotation: "+=360",
        duration: 0.8,
        ease: "none",
        repeat: -1 // this here makes it spin for eternity
    });
    playSFX("spin")
}

/**
 * This is a helper function to prevent currentRotation from endlessly increasing
 *
 * For example, 365 degrees gets normalized to 5.
 *
 * @param deg the degree to normalize
 * @returns {number} the normalized degree
 */
function normalizeDeg(deg) {
    return ((deg % 360) + 360) % 360;
}

/**
 * Stops the endless spin and sets currentRotation to the normalized current rotation of the wheel
 *
 */
function stopPreSpin() {
    if (preSpinTween) {
        preSpinTween.kill();
        preSpinTween = null;
    }
    const normalizedCurrentRotation = normalizeDeg(Number(gsap.getProperty(wheel, "rotation")));
    gsap.set(wheel, {rotation: normalizedCurrentRotation});
    currentRotation = normalizedCurrentRotation;
}

/**
 * Calculates the final angle to land on provided segment index
 * it will land on a random location within the segment to make it look organic
 * @param segmentIndex the segment index of the wheel (segment 1 has index 0..etc)
 * @returns {number} final angle to land on
 */
function angleForSegmentCenter(segmentIndex) {
    return (segmentIndex * SEGMENT_ANGLE) + gsap.utils.random(0, SEGMENT_ANGLE - 1);
}

function updateDisplayAndStopWheelAnimation(result, pointsToDisplay, ticketsToDisplay) {
    showSpinStatus(result);
    updateNavBarPointDisplay(pointsToDisplay);
    updatePointTicketDisplay(pointsToDisplay, ticketsToDisplay);
    const normalizedCurrentAngle = normalizeDeg(gsap.getProperty(wheel, "rotation"));
    gsap.set(wheel, {rotation: normalizedCurrentAngle})
    currentRotation = normalizedCurrentAngle;
    isSpinning = false;
    spinButton.disabled = false;
    if (sfxType) {
        playSFX(sfxType);
    }
}

/**
 * This function calculates the final rotation required for the wheel to make based off the wheel's current rotation as
 * well as the required rotation to land on provided by angleForSegmentCenter(segmentIndex)
 *
 * After that, it calls gsap to rotate the wheel to the required rotation, and if it's a jackpot, play the jackpot animation
 * once the wheel lands
 *
 * It also calls showSpinStatus() to show the result of the spin (Eg: " -500 points ")
 * @param segmentIndex segment index to land on
 * @param result the string result to display via showSpinStatus()
 * @param pointsToDisplay the newly updated user total points to display
 * @param ticketsToDisplay the newly updated user ticket count to display
 */
function resolveToSegment(segmentIndex, result, pointsToDisplay, ticketsToDisplay) {
    const target = angleForSegmentCenter(segmentIndex);

    const normalizedCurrentAngle = ((currentRotation % 360) + 360) % 360;
    const desiredEnd = -target;
    let delta = desiredEnd - normalizedCurrentAngle;
    delta = ((delta + 180) % 360) - 180;

    const totalDelta = delta - (BASE_NUM_OF_TURNS * 360); // negative because we spin clockwise to move segments under the pointer
    const finalRotation = currentRotation + totalDelta;

    isSpinning = true;
    spinButton.disabled = true;

    if (segmentIndex === 0) { // this means jackpot, so play the jackpot animation
        gsap.to(wheel, {
            rotation: finalRotation,
            duration: SPIN_DURATION,
            ease: "power3.out",
            onComplete: () => {
                playJackpotAnimation();
                updateDisplayAndStopWheelAnimation(result, pointsToDisplay, ticketsToDisplay);
            }
        });
    } else {
        gsap.to(wheel, {
            rotation: finalRotation,
            duration: SPIN_DURATION,
            ease: "power4.out",
            onComplete: () => {
                updateDisplayAndStopWheelAnimation(result, pointsToDisplay, ticketsToDisplay);
                window.jackpotUILock?.releasePoolDisplay();
            }
        });
    }
}

/**
 * shows the error message
 * @param msg error message to display
 */
function showError(msg) {
    stopPreSpin();
    hideSpinStatus();
    window.jackpotUILock?.releasePoolDisplay();
    spinErrorDisplay.textContent = msg;
    spinErrorDisplay.classList.remove("d-none");
}

function hideError() {
    spinErrorDisplay.textContent = "";
    spinErrorDisplay.classList.add("d-none");
}

/**
 * Displays the status html element and set the text to the msg
 * @param msg msg to display
 */
function showSpinStatus(msg) {
    spinResultDisplay.textContent = msg;
    spinResultDisplay.classList.remove("d-none");
}

function updateNavBarPointDisplay(newPointToDisplay) {
    const pointValue = Number(newPointToDisplay) || 0;

    navbarPointDisplay.textContent = pointValue.toFixed(0);
}

function updatePointTicketDisplay(newPointToDisplay, newTicketToDisplay) {
    const pointValue = Number(newPointToDisplay) || 0;

    pointBalance.textContent = pointValue.toFixed(0);
    ticketBalance.textContent = newTicketToDisplay;
}

function hideSpinStatus() {
    spinResultDisplay.textContent = "";
    spinResultDisplay.classList.add("d-none");
}

function convertWagerTextToBigInt(wagerText) {
    const [intPart, deciRawPart = ""] = wagerText.split("."); // split into 47 and 5
    const deciPartTwoDigits = (deciRawPart + "00").slice(0, 2); // 5 becomes 500 then "50"

    // here BigInt represents numbers in cents so 100n is equal to 1
    return (BigInt(intPart) * 100n) + BigInt(deciPartTwoDigits); // 47 * 100 => 4700 + 50 == 4750n== 47.5
}

function validateWheelWager(rawWagerText) {
    const errors = [];
    const pushUniqueErrorMsg = (msg) => {
        if (!errors.includes(msg)) errors.push(msg);
    };

    const FORMAT_ERROR_MSG = "Your wager must be at least one point and can have up to two decimal places.";
    const MAX_WAGER_ERROR_MSG = "Your wager cannot exceed the maximum wager limit of 999,999,999,999,999.99";
    const EXCEED_BALANCE_ERROR_MSG = "Your wager must not exceed your current balance.";
    const validWagerRegex = /^\d+(?:\.\d{1,2})?$/.test(rawWagerText); // digits only, and optionally 1–2 dp
    const userPointBalanceInCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);

    if (rawWagerText.length === 0) {
        pushUniqueErrorMsg(FORMAT_ERROR_MSG);
    }

    let wagerAmountInCents = null;
    try {
        wagerAmountInCents = convertWagerTextToBigInt(rawWagerText);
    } catch {
        // not numerically valid at all (eg "12abc.34") so skip numeric checks via null checks down the line
    }

    if (!validWagerRegex) {
        pushUniqueErrorMsg(FORMAT_ERROR_MSG);
        if (wagerAmountInCents !== null) { // means the input is numerically valid, but has too much decimal places
            const userBalanceCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
            if (wagerAmountInCents > userBalanceCents) {
                pushUniqueErrorMsg(EXCEED_BALANCE_ERROR_MSG);
            }
        }
        return errors;
    }

    if (wagerAmountInCents !== null) { // run the validation ONLY if the wager input is numerically valid
        if (wagerAmountInCents < 100n) {
            pushUniqueErrorMsg(FORMAT_ERROR_MSG);
        }
        const userBalanceCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
        if (wagerAmountInCents > userBalanceCents) {
            pushUniqueErrorMsg(EXCEED_BALANCE_ERROR_MSG);
        }
        const intPart = rawWagerText.split(".")[0] || "";
        if (intPart.length > 15) {
            pushUniqueErrorMsg(MAX_WAGER_ERROR_MSG);
        }
    }
    return errors;
}
function playSFX(type) {
    // Reset audio
    [winSFX, majorWinSFX, loseSFX, spinSFX].forEach(sfx => {
        sfx.pause();
        sfx.currentTime = 0;
    });

    switch(type) {
        case "win":
            winSFX.play();
            break;
        case "majorWin":
            majorWinSFX.play();
            break;
        case "lose":
            loseSFX.play();
            break;
        case "spin":
            spinSFX.play()
            break;
    }
}

async function submitSpinRequest() {
    try {
        const token = document.querySelector('meta[name="_csrf"]').content;
        const header = document.querySelector('meta[name="_csrf_header"]').content;
        let lastPoolBeforeSpin = parseInt(jackpotPoolText.textContent.replace(/,/g, '')) || 0;
        const rawWagerText = wagerInput.value.trim();

        spinButton.disabled = true;

        startPreSpinTween();
        window.jackpotUILock?.holdPoolDisplay(1000);

        const url = prefix + "/spin";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: rawWagerText
            })
        });
        const data = await res.json();

        if (!res.ok) {
            spinButton.disabled = false;
            showError(data.errorMessage);
            return;
        }

        if (typeof data.segmentIndex !== "number") {
            spinButton.disabled = false;
            showError("Invalid response from server.");
            return;
        }

        if (data.segmentIndex === 0) {
            window.jackpotUILock?.holdPoolDisplay(12000);
            if (typeof window.__updateJackpotDisplay === 'function') {
                window.__updateJackpotDisplay(lastPoolBeforeSpin);
            }
        }
        const currentPoints = parseFloat(pointBalance.textContent.replace(/,/g, '')) || 0;
        let message;
        if (data.appliedWinnings > 0) {
            message = data.result;
            sfxType = "win"
        } else if (data.appliedWinnings === 0 && data.rawWinnings > 0) {
            message = `No winnings (you are already at max points).`;
            sfxType = "win"
        } else if (data.appliedWinnings < 0) {
            message = data.result;
            sfxType = "lose"
        } else if (data.result.includes("WON THE JACKPOT") && currentPoints === POINT_MAX) {
            message = data.result + "No winnings (you are already at max points)."
            sfxType = "majorWin"
        } else {
            message = data.result;
        }

        const currentJackpot = parseFloat((document.getElementById("jackpotPool")?.textContent || "0").replace(/,/g, '')) || 0;
        if (currentJackpot >= JACKPOT_MAX && data.segmentIndex !== 0 && data.appliedWinnings < 0) {
            message = message ? `${message} \n Jackpot is at max.` : `Jackpot is at max.`;
        }

        stopPreSpin();
        resolveToSegment(data.segmentIndex, message, data.userPoints, data.userTicketBalance);

    } catch (err) {
        stopPreSpin();
        isSpinning = false;
        spinButton.disabled = false;
        showError("Network error. Please try again.");
        console.error(err);
    }
}

/**
 * Listens for the press of the "spin" button and posts a POST request for /spin to the server
 * While waiting for response it calls startPreSpinTween()
 *
 * Once it receives a response, it stops the pre spin, and calls resolveToSegmentIndex(segment, result)
 */
spinForm.addEventListener("submit", async (e) => {
    let lastPoolBeforeSpin = parseInt(jackpotPoolText.textContent.replace(/,/g, '')) || 0;

    e.preventDefault();

    if (isSpinning) return;

    showSpinStatus("Spinning…");
    hideError();

    const rawWagerText = wagerInput.value.trim();
    const errors = validateWheelWager(rawWagerText);
    if (errors.length) {
        showError(errors.join("\n"));
        return;
    }
    // Check if user is placing a big wager
    const wagerInCents = convertWagerTextToBigInt(rawWagerText);
    const userPointsInCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
    const ratio = Number(wagerInCents * 100n / userPointsInCents); // percent integer
    if (ratio >= 70) {
        new bootstrap.Modal(document.getElementById('confirmWager')).show();
    } else {
        await submitSpinRequest();
    }
});

document.getElementById('confirmHighWager').addEventListener('click', async () => {
    await submitSpinRequest();
});
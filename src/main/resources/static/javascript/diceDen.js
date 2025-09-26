gsap.registerPlugin(gsap.MotionPathPlugin)

const diceDenForm = document.getElementById("diceForm");
const diceDenErrorDisplay = document.getElementById("diceDenErrorDisplay");
const diceDenStatusDisplay = document.getElementById("diceDenStatusDisplay");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const diceWagerInput = document.getElementById("wagerAmount");
const betButton = document.getElementById("diceWagerButton");
const navbarPointDisplay = document.getElementById("navBarPointsDisplay");
const pointBalance = document.getElementById("pointBalance");
const ticketBalance = document.getElementById("ticketBalance");
const winningsDisplay = document.getElementById('profitAmount');
const winChanceDisplay = document.getElementById('rangeValue');
const winChanceSlider = document.getElementById('rollThresholdRange');
const multiplierDisplay = document.getElementById('multiplierValue');
const sliderValueDisplay = document.getElementById('sliderValue');

/**
 * shows the error message
 * @param msg error message to display
 */
function showDiceDenError(msg) {
    diceDenErrorDisplay.textContent = msg;
    diceDenErrorDisplay.classList.remove("d-none");
}

function hideDiceDenError() {
    diceDenErrorDisplay.textContent = "";
    diceDenErrorDisplay.classList.add("d-none");
}

function updatePointTicketDisplay(newPointToDisplay, newTicketToDisplay) {
    const pointValue = Number(newPointToDisplay) || 0;
    navbarPointDisplay.textContent = pointValue.toFixed(0);
    pointBalance.textContent = pointValue.toFixed(0);
    ticketBalance.textContent = newTicketToDisplay;
}

function convertWagerTextToBigInt(wagerText) {
    const [intPart, deciRawPart = ""] = wagerText.split("."); // split into 47 and 5
    const deciPartTwoDigits = (deciRawPart + "00").slice(0, 2); // 5 becomes 500 then "50"

    // here BigInt represents numbers in cents so 100n is equal to 1
    return (BigInt(intPart) * 100n) + BigInt(deciPartTwoDigits); // 47 * 100 => 4700 + 50 == 4750n== 47.5
}

// Adjust winnings, multiplier display depending on wager amount and win chance
function updateGameValues() {
    const raw = parseInt(winChanceSlider.value, 10);
    if (Number.isFinite(raw)) {
        sliderValueDisplay.textContent = raw.toString();   // <-- show raw value
    }
    const winChance = invertSlider(winChanceSlider)
    if (isNaN(winChance)) return;
    winChanceDisplay.textContent = winChance.toString();
    const multiplier = (100 / winChance) * 0.99;
    multiplierDisplay.textContent = `x${multiplier.toFixed(2)}`;

    const wagerAmount = parseFloat(diceWagerInput.value) || 0;
    const potentialWinnings = Math.floor(wagerAmount * multiplier);
    winningsDisplay.textContent = `Winnings: ${potentialWinnings}`;
}

function invertSlider(slider) {
    const min = parseInt(slider.min, 10) || 0;
    const max = parseInt(slider.max, 10) || 100;
    const rawValue = parseInt(slider.value, 10);
    return max - rawValue + min;
}

function validateDiceDenWager(rawWagerText) {
    const errors = [];
    const pushUniqueErrorMsg = (msg) => {
        if (!errors.includes(msg)) errors.push(msg);
    };
    const NOT_A_NUMBER = "The slider value must be a number."
    const OUT_OF_RANGE = "The slider value must be between 2 and 98 inclusive."
    const FORMAT_ERROR_MSG = "Your wager must be a non-zero positive whole number.";
    const WAGER_TOO_LARGE_ERROR = "Your wager must not exceed your current balance or exceed the limit of 999,999,999,999,999.";
    const INSUFFICIENT_TICKETS_ERROR_MSG = "You must have at least 1 ticket to place a wager.";
    const validWagerRegex = /^[1-9][0-9]*$/.test(rawWagerText); // digits only, and optionally 1–2 dp
    const rawTicketBalance = ticketBalance?.textContent?.trim() ?? "";
    const ticketBalanceValue = Number(rawTicketBalance.replace(/[^\d.-]/g, ""));

    if (rawWagerText.length === 0) {
        pushUniqueErrorMsg(FORMAT_ERROR_MSG);
    }

    let wagerAmountInCents = null;
    try {
        wagerAmountInCents = convertWagerTextToBigInt(rawWagerText);
    } catch {
        // not numerically valid at all (eg "12abc.34") so skip numeric checks via null checks down the line
    }

    if (!(Number.isFinite(ticketBalanceValue) && ticketBalanceValue >= 1)) {
        pushUniqueErrorMsg(INSUFFICIENT_TICKETS_ERROR_MSG);
    }

    if (!validWagerRegex) {
        pushUniqueErrorMsg(FORMAT_ERROR_MSG);
        if (wagerAmountInCents !== null) { // means the input is numerically valid, but has too much decimal places
            const userBalanceCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
            if (wagerAmountInCents > userBalanceCents) {
                pushUniqueErrorMsg(WAGER_TOO_LARGE_ERROR);
            }
        }
        return errors;
    }

    if (wagerAmountInCents !== null) { // run the validation ONLY if the wager input is numerically valid
        if (wagerAmountInCents < 100n) {
            pushUniqueErrorMsg(FORMAT_ERROR_MSG);
        }
        const userBalanceCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
        const limit = 999999999999999n;
        if (wagerAmountInCents > userBalanceCents || wagerAmountInCents > limit) {
            pushUniqueErrorMsg(WAGER_TOO_LARGE_ERROR);
        }
    }

    const value = invertSlider(winChanceSlider);
    if (isNaN(value)) {
        pushUniqueErrorMsg(NOT_A_NUMBER);
        return false;
    }
    if (value < 2 || value > 98) {
        pushUniqueErrorMsg(OUT_OF_RANGE);
        return false;
    }
    return errors;
}

// Disables bet button slider and input area
function setUIDisabled(disabled) {
    betButton.disabled = disabled;
    diceWagerInput.disabled = disabled;
    winChanceSlider.disabled = disabled;
}

// resets game elements of wager input, slider to default values
function resetGameElements() {
    setUIDisabled(false);
    diceWagerInput.value = "";
    winningsDisplay.textContent = "Winnings: 0";
    winChanceSlider.value = 50;
    sliderValueDisplay.value = 50;
    updateGameValues();
    const range = document.getElementById("rollThresholdRange")
    const value = (range.value - range.min) / (range.max - range.min) * 100;
    range.style.setProperty('--track-fill',
        `linear-gradient(to right, var(--CASINO-MUTED) ${value}%, var(--CASINO-GOLD) ${value}%)`);
    hideDiceDenError();
}

async function submitRequest() {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    const rawWagerText = diceWagerInput.value.trim();
    removeDiceResultDisplay("");
    try {
        setUIDisabled(true);
        playSFX("roll")
        const url = prefix + "/hop-n-roll";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: rawWagerText, // Server backend will automatically do new BigDecimal(String)
                winChance: invertSlider(winChanceSlider)
            })
        });
        const diceDenResponse = await res.json();

        if (!res.ok) {
            setUIDisabled(false);
            showDiceDenError(diceDenResponse.errorMessage);
        } else {
            const userPoints = diceDenResponse.userPointBalance
            const tickets = diceDenResponse.userTicketBalance
            const drawnNumber = diceDenResponse.drawnNumber
            const winnings = diceDenResponse.winnings
            updatePointTicketDisplay(userPoints, tickets);

            await startDiceAnimation(drawnNumber);

            if (diceDenResponse.status === "WON") {
                const winChance = invertSlider(winChanceSlider)
                if (isNaN(winChance)) return;
                winChanceDisplay.textContent = winChance.toString();
                const multiplier = (100 / winChance) * 0.99;
                if (multiplier > 3) {
                    playSFX("majorWin")
                } else {
                    playSFX("win")
                }

                updatePointTicketDisplay(userPoints + winnings, tickets)
                displayDiceResults(diceDenResponse.resultMessage);
            }

            if (diceDenResponse.status === "LOST") {
                playSFX("lose")
                updatePointTicketDisplay(userPoints + winnings, tickets)
                displayDiceResults(diceDenResponse.resultMessage);
            }
        }
        resetGameElements();
    } catch (err) {
        betButton.disabled = false;
        showDiceDenError(err.message);
    }
}

// Check wager input & slider to change winnings, multiplier
winChanceSlider.addEventListener('input', updateGameValues);
diceWagerInput.addEventListener('input', updateGameValues);


diceDenForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideDiceDenError();

    const rawWagerText = diceWagerInput.value.trim();
    const errors = validateDiceDenWager(rawWagerText);

    if (errors.length) {
        showDiceDenError(errors.join("\n"));
        return;
    }

    // Check if user is placing a big wager
    const wagerInCents = convertWagerTextToBigInt(rawWagerText);
    const userPointsInCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
    const ratio = Number(wagerInCents * 100n / userPointsInCents); // percent integer
    if (ratio >= 70) {
        new bootstrap.Modal(document.getElementById('confirmWager')).show();
    } else {
        await submitRequest();
    }
})

document.getElementById('confirmHighWager').addEventListener('click', async () => {
    await submitRequest();
});

function startDiceAnimation(drawnNumber) {
    return new Promise((res) => {
        const overlay = document.getElementById("animationOverlay");
        const diceImage = document.getElementById("diceDenSVG");
        const diceImageOutline = document.getElementById("diceDenOutlineSVG");
        const drawnNumberLabel = document.getElementById("drawnNumberLabel");
        drawnNumberLabel.textContent = drawnNumber;

        gsap.set(overlay, {display: "flex"});

        gsap.set([diceImage, diceImageOutline, drawnNumberLabel], {
            position: "fixed",
            left: "50%",
            top: "50%",
            xPercent: -50,
            yPercent: -50,
            transformOrigin: "50% 50%",
            willChange: "transform"
        });

        gsap.set([diceImage, diceImageOutline], {
            scale: 0.1,
            opacity: 0,
            rotation: 0
        });
        gsap.set(drawnNumberLabel, {
            opacity: 0,
            scale: 0.9
        });

        const tl = gsap.timeline({
            onComplete() {
                gsap.set(overlay, {display: "none"});
                res();
            }
        });
        // zoom into frame
        tl.add("in")
            .to([diceImage, diceImageOutline], {
                duration: 0.8,
                opacity: 1,
                scale: 1,
                rotation: 600,
                ease: "linear"
            }, "in");

        // stop spin, show number
        tl.to([diceImage, diceImageOutline], {
            duration: 0.1,
            opacity: 1,
            scale: 1,
            rotation: 600,
            ease: "linear"
        });

        // hold spin and fade out outline
        tl.add("hold")
            .to(diceImage, {
                duration: 0.4,
                rotation: "+=0",
                ease: "none"
            }, "hold")
            .to(diceImageOutline, {
                duration: 0.1,
                opacity: 0,
                ease: "power1.out"
            }, "hold+=0.05");

        // show number then fade
        tl.add("number")
            .to(drawnNumberLabel, {
                duration: 0.25,
                opacity: 1,
                ease: "power2.out"
            }, "number")
            .to({}, {duration: 1}) // keeps num visible for longer
            .to(drawnNumberLabel, {
                duration: 0.25,
                opacity: 0,
                ease: "power1.in"
            });

        // ease back out
        tl.to(drawnNumberLabel, {
            duration: 0.25,
            opacity: 0,
            ease: "power2.out"
        });
        tl.to(diceImage, {
            duration: 1,
            opacity: 0,
            scale: 0.1,
            rotation: "+=360",
            ease: "linear"
        }, "<");
    });
}

function displayDiceResults(msg) {
    diceDenStatusDisplay.textContent = msg;
    diceDenStatusDisplay.classList.remove("d-none");
}

function removeDiceResultDisplay() {
    diceDenStatusDisplay.textContent = "";
    diceDenStatusDisplay.classList.add("d-none");
}

function playSFX(type) {
    const winSFX = document.getElementById("win-sfx");
    const majorWinSFX = document.getElementById("major-win-sfx");
    const loseSFX = document.getElementById("lose-sfx");
    const rollSFX = document.getElementById("dice-roll-sfx");

    // Reset audio
    [winSFX, majorWinSFX, loseSFX, rollSFX].forEach(sfx => {
        sfx.pause();
        sfx.currentTime = 0;
    });

    switch (type) {
        case "win":
            winSFX.play();
            break;
        case "majorWin":
            majorWinSFX.play();
            break;
        case "lose":
            loseSFX.play();
            break;
        case "roll":
            rollSFX.play()
            break;
    }
}
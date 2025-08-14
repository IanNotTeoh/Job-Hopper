const wheel = document.getElementById("wheel");
const spinForm = document.getElementById("spinForm");
const wagerInput = document.getElementById("wagerAmount");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const spinButton = spinForm.querySelector("button[type='submit']");
const spinResultDisplay = document.getElementById("spinResult");


const NUM_OF_SEGMENTS = 30;
const SEGMENT_ANGLE = 360 / NUM_OF_SEGMENTS;
// the least number of turns the wheel will make
const BASE_NUM_OF_TURNS = 6;
const SPIN_DURATION = 5;

let isSpinning = false;
// the current rotation of the wheel
let currentRotation = 0;
let preSpinTween = null;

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
 */
function resolveToSegment(segmentIndex, result) {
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
                // TODO REPLACE WITH ACTUAL POINT GAIN/LOSS EG: -500 POINTS WHEN WE IMPLEMENT POINT CALCULATION
                showSpinStatus("You rolled " + result);
                const normalizedCurrentAngle = normalizeDeg(gsap.getProperty(wheel, "rotation"));
                gsap.set(wheel, {rotation: normalizedCurrentAngle})
                currentRotation = normalizedCurrentAngle;
                isSpinning = false;
                spinButton.disabled = false;
            }
        });
    } else {
        gsap.to(wheel, {
            rotation: finalRotation,
            duration: SPIN_DURATION,
            ease: "power4.out",
            onComplete: () => {
                // TODO REPLACE WITH ACTUAL POINT GAIN/LOSS EG: -500 POINTS WHEN WE IMPLEMENT POINT CALCULATION
                showSpinStatus("You rolled " + result);
                const normalizedCurrentAngle = normalizeDeg(gsap.getProperty(wheel, "rotation"));
                gsap.set(wheel, {rotation: normalizedCurrentAngle})
                currentRotation = normalizedCurrentAngle;
                isSpinning = false;
                spinButton.disabled = false;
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
    // TODO: Actually display error message properly when doing U600-15-T4. Not too hard just copy tags
    alert(msg);
}

/**
 * Displays the status html element and set the text to the msg
 * @param msg msg to display
 */
function showSpinStatus(msg) {
    spinResultDisplay.textContent = msg;
    spinResultDisplay.classList.remove("d-none");
}

function hideSpinStatus() {
    spinResultDisplay.textContent = "";
    spinResultDisplay.classList.add("d-none");
}

/**
 * Listens for the press of the "spin" button and posts a POST request for /spin to the server
 * While waiting for response it calls startPreSpinTween()
 *
 * Once it receives a response, it stops the pre spin, and calls resolveToSegmentIndex(segment, result)
 */
spinForm.addEventListener("submit", async (e) => {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    e.preventDefault();

    if (isSpinning) return;

    showSpinStatus("Spinning…");

    const wager = Number(wagerInput.value);
    if (!Number.isFinite(wager) || wager < 1 || !Number.isSafeInteger(wager)) {
        showError("Your wager must be a non-zero positive whole number");
        return;
    }

    try {
        spinButton.disabled = true;

        startPreSpinTween();

        const url = prefix + "/spin";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: wager
            })
        });

        if (res.status === 401) {
            spinButton.disabled = false;
            showError("Please log in to spin.");
            return;
        }
        if (!res.ok) {
            spinButton.disabled = false;
            showError("Spin failed. Please try again.");
            return;
        }

        const data = await res.json();
        if (typeof data.segmentIndex !== "number") {
            spinButton.disabled = false;
            showError("Invalid response from server.");
            return;
        }

        stopPreSpin();
        resolveToSegment(data.segmentIndex, data.result);
    } catch (err) {
        stopPreSpin();
        isSpinning = false;
        spinButton.disabled = false;
        showError("Network error. Please try again.");
        console.error(err);
    }
});
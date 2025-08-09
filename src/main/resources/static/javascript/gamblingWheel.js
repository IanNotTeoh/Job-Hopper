const wheel = document.getElementById("wheel");
const spinForm = document.getElementById("spinForm");
const wagerInput = document.getElementById("wagerAmount");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const spinButton = spinForm.querySelector("button[type='submit']");
const spinResultDisplay = document.getElementById("spinResult");


const NUM_OF_SEGMENTS = 30;
const SEGMENT_ANGLE = 360 / NUM_OF_SEGMENTS;
const BASE_NUM_OF_TURNS = 6;
const SPIN_DURATION = 5;

let isSpinning = false;
let currentRotation = 0;
let preSpinTween = null;

// in case anyone is confused, tween is gsap's term for animation
function startPreSpinTween() {
    preSpinTween = gsap.to(wheel, {
        rotation: "+=360",
        duration: 0.8,
        ease: "none",
        repeat: -1 // this here makes it spin for eternity
    });
}

// This is a helper function to prevent currentRotation from endlessly increasing
function normalizeDeg(deg) {
    return ((deg % 360) + 360) % 360;
}

function stopPreSpin() {
    if (preSpinTween) {
        preSpinTween.kill();
        preSpinTween = null;
    }
    const normalizedCurrentRotation = normalizeDeg(Number(gsap.getProperty(wheel, "rotation")));
    gsap.set(wheel, {rotation: normalizedCurrentRotation});
    currentRotation = normalizedCurrentRotation;
}

function angleForSegmentCenter(segmentIndex) {
    return (segmentIndex * SEGMENT_ANGLE) + gsap.utils.random(0, SEGMENT_ANGLE - 1);
}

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

    if (segmentIndex === 0) {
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

function showError(msg) {
    // TODO: Actually display error message properly when doing U600-15-T4. Not too hard just copy tags
    alert(msg);
}

function showSpinStatus(msg) {
    spinResultDisplay.textContent = msg;
    spinResultDisplay.classList.remove("d-none");
}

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
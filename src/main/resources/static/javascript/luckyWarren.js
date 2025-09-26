const luckyWarrenForm = document.getElementById("luckyWarrenForm");
const luckyWarrenErrorDisplay = document.getElementById("luckyWarrenErrorDisplay");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const warrenWagerInput = document.getElementById("wagerAmount");
const betButton = document.getElementById("warrenBetButton");
const navbarPointDisplay = document.getElementById("navBarPointsDisplay");
const pointBalance = document.getElementById("pointBalance");
const ticketBalance = document.getElementById("ticketBalance");
const buttonContainer = document.getElementById("kenoGrid");
const luckyWarrenStatusDisplay = document.getElementById("luckyWarrenStatusDisplay");
const selectedButtons = new Set();
const drawnSystemNumbers = new Set();
const matchedNumbers = new Set();
const resultMessage = "";
const MAX_SELECTION_NUMBER = 10;
import {animation, playSFX} from "./luckyWarrenAnimation.js";

/**
 * Handles clicks on Keno number buttons.
 *
 * - Toggles a button between selected and unselected.
 * - Tracks selected numbers in `selectedButtons`.
 * - Limits the user to MAX_SELECTION_NUMBER choices (10).
 * - Disables unselected buttons once the max is reached.
 */
buttonContainer.addEventListener('click', (event) => {
    const clickedButton = event.target.closest(".btn-keno");
    if (!clickedButton) return;

    const buttonNumberString = clickedButton.dataset.number;
    const buttonNumber = Number(buttonNumberString);
    if (!Number.isInteger(buttonNumber) || buttonNumber > 40 || buttonNumber < 1) return;

    if (selectedButtons.size < MAX_SELECTION_NUMBER) {
        if (!(selectedButtons.has(buttonNumber))) {
            selectedButtons.add(buttonNumber);
            clickedButton.setAttribute("aria-pressed", "true");
            checkMaxSelection(true);
        } else {
            selectedButtons.delete(buttonNumber);
            clickedButton.setAttribute("aria-pressed", "false");
            checkMaxSelection(false);
        }
    } else {
        if (selectedButtons.has(buttonNumber)) {
            selectedButtons.delete(buttonNumber);
            clickedButton.setAttribute("aria-pressed", "false");
            checkMaxSelection(false);
        }
    }

    function checkMaxSelection(increase) {
        if (selectedButtons.size >= 10 && increase) {
            document.querySelectorAll(".btn-keno").forEach(btn => {
                const buttonNumber = Number(btn.dataset.number);
                btn.disabled = !selectedButtons.has(buttonNumber);
            })
        } else if (selectedButtons.size === 9 && !increase) {
            document.querySelectorAll(".btn-keno").forEach(btn => {
                btn.disabled = false;
            });
        }
    }
});

/**
 * shows the error message
 * @param msg error message to display
 */
function showLuckyWarrenError(msg) {
    luckyWarrenErrorDisplay.textContent = msg;
    luckyWarrenErrorDisplay.classList.remove("d-none");
}

function hideLuckyWarrenError() {
    luckyWarrenErrorDisplay.textContent = "";
    luckyWarrenErrorDisplay.classList.add("d-none");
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

function validateLuckyWarrenWager(rawWagerText) {
    const errors = [];
    const pushUniqueErrorMsg = (msg) => {
        if (!errors.includes(msg)) errors.push(msg);
    };
    const MAX_WARREN_SELECTION_REACHED = "You have reached the maximum grid numbers you can select";
    const INSUFFICIENT_WARREN_SELECTION = "You must select at least 1 grid number";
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

    if (!selectedButtons || selectedButtons.size === 0) {
        pushUniqueErrorMsg(INSUFFICIENT_WARREN_SELECTION);
    }

    if (selectedButtons.size > 10) {
        pushUniqueErrorMsg(MAX_WARREN_SELECTION_REACHED);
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
    return errors;
}

async function submitRequest() {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    const rawWagerText = warrenWagerInput.value.trim();
    try {
        betButton.disabled = true;

        const userPointsBefore = Number(navbarPointDisplay.textContent);
        const wagerPoints = Number(rawWagerText);
        const tempPoints = userPointsBefore - wagerPoints;
        const tempTickets = Number(ticketBalance.textContent) - 1;
        updatePointTicketDisplay(tempPoints, tempTickets);

        const url = prefix + "/warren-wager";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: rawWagerText, // Server backend will automatically do new BigDecimal(String)
                drawnSystemNumbers: Array.from(drawnSystemNumbers),
                matchedNumbers: Array.from(matchedNumbers),
                selectedNumbers: Array.from(selectedButtons),
                resultMessage: resultMessage
            })
        });
        const luckyWarrenWagerResponse = await res.json();

        if (!res.ok) {
            betButton.disabled = false;
            showLuckyWarrenError(luckyWarrenWagerResponse.errorMessage);
        } else {
            luckyWarrenStatusDisplay.textContent = "";
            luckyWarrenStatusDisplay.classList.add("d-none");
            animation(
                luckyWarrenWagerResponse.drawnSystemNumbers,
                luckyWarrenWagerResponse.matchedNumbers,
                luckyWarrenWagerResponse.resultMessage,
                () => {
                    betButton.disabled = false;
                    playSound(luckyWarrenWagerResponse, wagerPoints, userPointsBefore);
                    updatePointTicketDisplay(luckyWarrenWagerResponse.userPointBalance,
                        luckyWarrenWagerResponse.userTicketBalance);
                }
            );
            selectedButtons.clear();
        }
    } catch (err) {
        betButton.disabled = false;
        showLuckyWarrenError("Network error. Please try again.");
        console.error(err);
    }
}

luckyWarrenForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideLuckyWarrenError();

    const rawWagerText = warrenWagerInput.value.trim();
    const errors = validateLuckyWarrenWager(rawWagerText);

    if (errors.length) {
        showLuckyWarrenError(errors.join("\n"));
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

function playSound(luckyWarrenWagerResponse, wagerPoints, userPointsBefore) {
    let winnings = luckyWarrenWagerResponse.userPointBalance - userPointsBefore;

    console.info("winnings: " + winnings);
    console.info("wager: " + wagerPoints);

    if (winnings > wagerPoints * 3) {
        playSFX('winSFX')
    } else if (winnings > 0) {
        console.log("minor winnings");
        playSFX('minorWinSFX')
    } else {
        console.log("lose");
        playSFX('loseSFX')
    }
}

document.getElementById('confirmHighWager').addEventListener('click', async () => {
    await submitRequest();
});
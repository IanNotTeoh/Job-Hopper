const grid = document.querySelector('.carrot-cache-grid');
const carrotCacheForm = document.getElementById("carrotCacheForm");
const carrotCacheErrorDisplay = document.getElementById("carrotCacheErrorDisplay");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const carrotWagerInput = document.getElementById("wagerAmount");
const betButton = document.getElementById("carrotBetButton");
const navbarPointDisplay = document.getElementById("navBarPointsDisplay");
const pointBalance = document.getElementById("pointBalance");
const ticketBalance = document.getElementById("ticketBalance");
let currentGameId = null;

document.addEventListener("DOMContentLoaded", function () {
    lockGrid(true)
})
async function handleTileClick(btn, buttonNumber) {
    if (!currentGameId)
        return showCarrotCacheError("No active game. Place a wager first.");
    lockGrid(true);
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;

    try {
        console.log(buttonNumber)
        const url = prefix + "/carrot-wager/" + currentGameId + "/click";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                tileIndex: buttonNumber,
            })
        });
        const payload = await res.json();
        if (!res.ok ) {
            return showCarrotCacheError(payload.errorMessage);
        }


        if (payload.status === "ACTIVE") {
            if (buttonNumber != payload.tileIndexClicked) {
                return showCarrotCacheError(
                    "An error has occurred. Please try again later."
                );
            } else{
                revealSingle(btn, payload.tileOutcome);
                hideCarrotCacheError();
                lockGrid(false);
                return;}
        }
        if (payload.status === "WON") {
            console.log("WON")
            revealBoard(payload.revealedTiles);
            hideCarrotCacheError();
            setTimeout(() => {
                resetGridUI();
            }, 2000);
            return;
        }
        if (payload.status === "LOST") {
            console.log("LOST")
            revealBoard(payload.revealedTiles);
            hideCarrotCacheError();
            setTimeout(() => {
                resetGridUI();
            }, 2000);
            return;
        }
    }catch{

    }

}
function resetGridUI() {
    grid.querySelectorAll('.hidden-cache-button').forEach(b => {
        b.classList.remove('revealed', 'reveal-win', 'reveal-lose');
        b.textContent = "?";
        b.removeAttribute('aria-pressed');
        b.disabled = false;
    });
    currentGameId = null;
    lockGrid(true);
    betButton.disabled = false;
}

function revealSingle(btn, outcome) {
    const isCarrot = outcome === 0;
    btn.classList.add('revealed', isCarrot ? 'reveal-win' : 'reveal-lose');
    btn.textContent = '';
    btn.setAttribute('aria-pressed', 'true');
    btn.disabled = true;
}
function revealBoard(board) {
    if (!Array.isArray(board) || board.length !== 25) return;

    grid.querySelectorAll('.hidden-cache-button').forEach(b => {
        const idx = Number(b.dataset.number) - 1;
        const v = board[idx];
        if (v === 0 || v === 1) revealSingle(b, v);
    });
}


/**
 * This just locks all the grid buttons for carrot cache
 * @param lock true/false bool
 */
function lockGrid(lock) {
    grid.setAttribute('aria-busy', lock ? 'true' : 'false');
    grid.querySelectorAll('.hidden-cache-button').forEach(gridButton => {
        if (!gridButton.classList.contains('revealed')) {
            gridButton.disabled = lock;
        }
    });
}

/**
 * shows the error message
 * @param msg error message to display
 */
function showCarrotCacheError(msg) {
    carrotCacheErrorDisplay.textContent = msg;
    carrotCacheErrorDisplay.classList.remove("d-none");
}

function hideCarrotCacheError() {
    carrotCacheErrorDisplay.textContent = "";
    carrotCacheErrorDisplay.classList.add("d-none");
}

function updatePointTicketDisplay(newPointToDisplay, newTicketToDisplay) {
    const pointValue = Number(newPointToDisplay) || 0;
    navbarPointDisplay.textContent = pointValue.toFixed(0);
    pointBalance.textContent = pointValue.toFixed(0);
    ticketBalance.textContent = newTicketToDisplay;
}

grid.addEventListener('click', async (event) => {
    const clickedButton = event.target.closest('button.hidden-cache-button');
    if (!clickedButton || clickedButton.disabled || clickedButton.classList.contains('revealed')) return;

    const buttonNumber = Number(clickedButton.dataset.number);
    await handleTileClick(clickedButton, buttonNumber);
});

function convertWagerTextToBigInt(wagerText) {
    const [intPart, deciRawPart = ""] = wagerText.split("."); // split into 47 and 5
    const deciPartTwoDigits = (deciRawPart + "00").slice(0, 2); // 5 becomes 500 then "50"

    // here BigInt represents numbers in cents so 100n is equal to 1
    return (BigInt(intPart) * 100n) + BigInt(deciPartTwoDigits); // 47 * 100 => 4700 + 50 == 4750n== 47.5
}

function validateCarrotCacheWager(rawWagerText) {
    const errors = [];
    const pushUniqueErrorMsg = (msg) => {
        if (!errors.includes(msg)) errors.push(msg);
    };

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

    if (!(Number.isFinite(ticketBalanceValue) && ticketBalanceValue >= 1)) {
        pushUniqueErrorMsg(INSUFFICIENT_TICKETS_ERROR_MSG);
    }
    return errors;
}

async function submitRequest() {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    const rawWagerText = carrotWagerInput.value.trim();

    try {
        betButton.disabled = true;

        const url = prefix + "/carrot-wager";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: rawWagerText // Server backend will automatically do new BigDecimal(String)
            })
        });
        const carrotCacheWagerResponse = await res.json();
        console.log(carrotCacheWagerResponse)

        if (!res.ok) {
            betButton.disabled = false;
            showCarrotCacheError(carrotCacheWagerResponse.errorMessage);
        } else {
            currentGameId = carrotCacheWagerResponse.gameId;
            updatePointTicketDisplay(carrotCacheWagerResponse.userPointBalance, carrotCacheWagerResponse.userTicketBalance);
            betButton.disabled = true;
            lockGrid(false)
        }
    } catch (err) {
        betButton.disabled = false;
        showCarrotCacheError("Network error. Please try again.");
        console.error(err);
    }
}

carrotCacheForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideCarrotCacheError();

    const rawWagerText = carrotWagerInput.value.trim();
    const errors = validateCarrotCacheWager(rawWagerText);

    if (errors.length) {
        showCarrotCacheError(errors.join("\n"));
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
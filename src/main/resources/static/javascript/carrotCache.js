const grid = document.querySelector('.carrot-cache-grid');
const wagerForm = document.getElementById("carrotCacheForm");
const cashoutForm = document.getElementById("cashoutForm");
const cashoutButton = document.getElementById("cashoutButton");
const carrotCacheStatus = document.getElementById("carrotCacheStatusDisplay");
const carrotCacheWagerErrorDisplay = document.getElementById("carrotCacheWagerErrorDisplay");
const carrotCacheBombsErrorDisplay = document.getElementById("carrotCacheBombsErrorDisplay");
const carrotCacheResult = document.getElementById("carrotCacheResult");
const userId = document.getElementById('currentUserId')?.dataset.userId;
const prefix = document.head.getAttribute('data-context-path') || "";
const carrotWagerInput = document.getElementById("wagerAmount");
const betButton = document.getElementById("carrotBetButton");
const navbarPointDisplay = document.getElementById("navBarPointsDisplay");
const pointBalance = document.getElementById("pointBalance");
const ticketBalance = document.getElementById("ticketBalance");
const bombCounter = document.getElementById("bombCounter");
const token = document.querySelector('meta[name="_csrf"]').content;
const header = document.querySelector('meta[name="_csrf_header"]').content;
const betSFX = document.getElementById("bet-sfx");
const bombSFX = document.getElementById("bomb-sfx");
const carrotSFX = document.getElementById("carrot-sfx");
const cashOutSFX = document.getElementById("cash-out-sfx");
const cashOutBigSFX = document.getElementById("cash-out-big-sfx");
let pointsBeforeCashout = 0;
let wager = 0;
let currentGameId = null;
let hasMadeBet = false;
let hasMadeSelection = false;

document.addEventListener("DOMContentLoaded", function () {
    lockGrid(true)
    const menu = document.querySelector("#bombDropdownWrap .dropdown-menu");
    const label = document.getElementById("bombDropdownLabel");


    if (!menu || !label || !bombCounter) return;
    label.textContent = bombCounter.value || "3";

    // Setting the bomb counter
    menu.addEventListener("click", (e) => {
        const btn = e.target.closest(".dropdown-item");
        if (!btn) return;
        const val = btn.dataset.value || btn.textContent.trim();
        bombCounter.value = val;
        label.textContent = val;
        menu.querySelectorAll(".dropdown-item.active").forEach(option => option.classList.remove("active"));
        btn.classList.add("active");
        bombCounter.dispatchEvent(new Event("change", { bubbles: true }));
    });
})

window.addEventListener("beforeunload", function (e) {
    if (hasMadeBet || hasMadeSelection) {
        e.preventDefault();
        e.returnValue = '';
    }
});

async function handleTileClick(btn, buttonNumber) {
    if (!currentGameId)
        return showCarrotCacheError(carrotCacheWagerErrorDisplay, "No active game. Place a wager first.");
    lockGrid(true);
    cashoutButton.disabled = true;
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    hasMadeSelection = true;
    if (hasMadeBet) {
        hideBetFormAndActivateCashoutDisplay();
        betButton.disabled = false;
    }
    try {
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
        if (!res.ok) {
            return showCarrotCacheError(carrotCacheWagerErrorDisplay, payload.errorMessage);
        }
        handleCarrotCachePayload(payload, btn, buttonNumber);
    } catch (err) {
        cashoutButton.disabled = false;
        hideCashoutFormAndShowBetForm();
        const message = err?.message || String(err) || "Network error. Please try again.";
        showCarrotCacheError(carrotCacheWagerErrorDisplay, message);
    }
}

function handleCarrotCachePayload(payload, btn, buttonNumber) {
    if (payload.status === "ACTIVE") {
        if (buttonNumber !== payload.tileIndexClicked) {
            hideCashoutFormAndShowBetForm()
            return showCarrotCacheError(carrotCacheWagerErrorDisplay,
                "An error has occurred. Please try again later."
            );
        } else {
            revealSingle(btn, payload.tileOutcome);
            carrotCacheStatus.textContent = "Current Winnings: " + payload.currentWinnings;
            hideCarrotCacheError(carrotCacheWagerErrorDisplay);
            hideCarrotCacheError(carrotCacheBombsErrorDisplay);
            lockGrid(false);
            cashoutButton.disabled = false;
            return;
        }
    }
    if (payload.status === "WON") {
        revealBoard(payload.revealedTiles, false);
        hideCarrotCacheError(carrotCacheWagerErrorDisplay);
        hideCarrotCacheError(carrotCacheBombsErrorDisplay);
        displayCarrotResults(payload.resultMessage);
        setTimeout(() => {
            resetGridUI();
            removeCarrotResultDisplay();
        }, 2000);
        return;
    }
    if (payload.status === "LOST") {
        revealBoard(payload.revealedTiles, true);
        hideCarrotCacheError(carrotCacheWagerErrorDisplay);
        hideCarrotCacheError(carrotCacheBombsErrorDisplay);
        displayCarrotResults(payload.resultMessage);
        setTimeout(() => {
            resetGridUI();
            removeCarrotResultDisplay();
        }, 2000);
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
    bombCounter.disabled = false;
    cashoutButton.disabled = false;
    hideCashoutFormAndShowBetForm();
    hasMadeBet = false;
}

function revealSingle(btn, isBomb, playSound = true) {
    if (isBomb) {
        btn.classList.add('revealed', 'reveal-lose');
    } else {
        btn.classList.add('revealed', 'reveal-win');
        if (playSound) playSFX('carrot');
    }
    btn.textContent = '';
    btn.setAttribute('aria-pressed', 'true');
    btn.disabled = true;
}

function revealBoard(board, byBomb, pointsAfterCashout = null) {
    if (!Array.isArray(board) || board.length !== 25) return;

    grid.querySelectorAll('.hidden-cache-button').forEach(b => {
        const idx = Number(b.dataset.number) - 1;
        const v = board[idx];
        if (v === 0 || v === 1) revealSingle(b, v, false);
    });

    if (byBomb) {
        playSFX('bomb');
    } else if (pointsAfterCashout !== null) {
        console.log(pointBalance, pointsBeforeCashout)
        if (pointBalance-pointsBeforeCashout >= wager * 1.8) {
            playSFX('cashOutBig');
        } else {
            playSFX('cashOut');
        }
    }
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
 * Shows the error message for the respective field (either wager input or bombs input)
 * @param errorElement the page element to update with the message
 * @param msg error message to display
 */
function showCarrotCacheError(errorElement, msg) {
    errorElement.textContent = msg;
    errorElement.classList.remove("d-none");
}

function hideCarrotCacheError(errorElement) {
    errorElement.textContent = "";
    errorElement.classList.add("d-none");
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

function hideBetFormAndActivateCashoutDisplay() {
    wagerForm.classList.add("d-none");
    cashoutForm.classList.remove("d-none");
    carrotCacheStatus.textContent = "Current Winnings: 0";
}

function hideCashoutFormAndShowBetForm() {
    wagerForm.classList.remove("d-none");
    carrotCacheStatus.textContent = "";
    cashoutForm.classList.add("d-none");
    hasMadeBet = false;
    hasMadeSelection = false;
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

function validateCarrotCacheBombs(rawBombsInput) {
    const errors = [];
    const pushUniqueErrorMsg = (msg) => {
        if (!errors.includes(msg)) errors.push(msg);
    };

    const BOMB_ERROR_MSG = "The chosen number of bombs is invalid.";
    const bombCountNumber = Number(rawBombsInput);

    if (!Number.isInteger(bombCountNumber) || bombCountNumber > 24 || bombCountNumber < 1) {
        pushUniqueErrorMsg(BOMB_ERROR_MSG);
    }

    return errors;
}

async function submitWagerRequest() {
    const rawWagerText = carrotWagerInput.value.trim();
    const rawBombCount = bombCounter.value.trim();
    try {
        betButton.disabled = true;
        pointsBeforeCashout = Number(navbarPointDisplay.textContent);
        bombCounter.disabled = true;

        const url = prefix + "/carrot-wager";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                wagerPoints: rawWagerText, // Server backend will automatically do new BigDecimal(String)
                bombCount: rawBombCount
            })
        });
        const carrotCacheWagerResponse = await res.json();

        if (!res.ok) {
            betButton.disabled = false;
            bombCounter.disabled = false;
            showCarrotCacheError(carrotCacheWagerErrorDisplay, carrotCacheWagerResponse.errorMessage);
        } else {
            playSFX('bet')
            hasMadeBet = true;
            wager = Number(carrotWagerInput.value.trim())
            if (hasMadeSelection) {
                hideBetFormAndActivateCashoutDisplay();
                betButton.disabled = false;
                bombCounter.disabled = false;
            }
            carrotWagerInput.value = "";
            currentGameId = carrotCacheWagerResponse.gameId;
            updatePointTicketDisplay(carrotCacheWagerResponse.userPointBalance, carrotCacheWagerResponse.userTicketBalance);
            lockGrid(false)
        }
    } catch (err) {
        betButton.disabled = false;
        bombCounter.disabled = false;
        const message = err?.message || String(err) || "Network error. Please try again.";
        showCarrotCacheError(carrotCacheWagerErrorDisplay, message);
    }
}

wagerForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideCarrotCacheError(carrotCacheWagerErrorDisplay);

    const rawWagerText = carrotWagerInput.value.trim();
    const rawBombsInput = bombCounter.value.trim();
    const wagerErrors = validateCarrotCacheWager(rawWagerText);
    const bombsErrors = validateCarrotCacheBombs(rawBombsInput);

    if (wagerErrors.length) {
        showCarrotCacheError(carrotCacheWagerErrorDisplay, wagerErrors.join("\n"));
    } else { hideCarrotCacheError(carrotCacheWagerErrorDisplay); }

    if (bombsErrors.length) {
        showCarrotCacheError(carrotCacheBombsErrorDisplay, bombsErrors.join("\n"));
    } else { hideCarrotCacheError(carrotCacheBombsErrorDisplay); }

    if (wagerErrors.length || bombsErrors.length) {
        return;
    }

    // Check if user is placing a big wager
    const wagerInCents = convertWagerTextToBigInt(rawWagerText);
    const userPointsInCents = convertWagerTextToBigInt(navbarPointDisplay.textContent);
    const ratio = Number(wagerInCents * 100n / userPointsInCents); // percent integer
    if (ratio >= 70) {
        new bootstrap.Modal(document.getElementById('confirmWager')).show();
    } else {
        await submitWagerRequest();
    }
})
document.getElementById("cashoutButton").addEventListener("click", async (event) => {
    event.preventDefault();
    hideCarrotCacheError(carrotCacheWagerErrorDisplay);
    hideCarrotCacheError(carrotCacheBombsErrorDisplay);
    lockGrid(true);
    // call to backend to cashout
    try {
        betButton.disabled = true;
        bombCounter.disabled = true;
        cashoutButton.disabled = true;

        const url = prefix + "/carrot-wager/cashout/" + currentGameId;
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userID: userId,
                gameId: currentGameId
            })
        });
        const cashoutResponse = await res.json();
        const pointValue = Number(cashoutResponse.userPointBalance) || 0;
        navbarPointDisplay.textContent = pointValue.toFixed(0);
        pointBalance.textContent = pointValue.toFixed(0);
        displayCarrotResults(cashoutResponse.resultMessage);
        revealBoard(cashoutResponse.revealedTiles, false, pointValue)
        setTimeout(() => {
            resetGridUI();
            removeCarrotResultDisplay();
        }, 5000);
    } catch (err) {
        const message = err?.message || String(err) || "Network error. Please try again.";
        showCarrotCacheError(carrotCacheWagerErrorDisplay, message);
    }
});

grid.addEventListener('click', async (event) => {
    const clickedButton = event.target.closest('button.hidden-cache-button');
    if (!clickedButton || clickedButton.disabled || clickedButton.classList.contains('revealed')) return;

    const buttonNumber = Number(clickedButton.dataset.number);
    await handleTileClick(clickedButton, buttonNumber);
});


document.getElementById('confirmHighWager').addEventListener('click', async () => {
    await submitWagerRequest();
});

function displayCarrotResults(msg) {
    carrotCacheResult.textContent = msg;
    carrotCacheResult.classList.remove("d-none");
}

function removeCarrotResultDisplay() {
    carrotCacheResult.textContent = "";
    carrotCacheResult.classList.add("d-none");
}

function playSFX(type) {
    [betSFX, bombSFX, carrotSFX, cashOutSFX].forEach(sfx => {
        sfx.pause();
        sfx.currentTime = 0;
    });

    switch(type) {
        case "bet":
            betSFX.play();
            break;
        case "bomb":
            bombSFX.play();
            break;
        case "carrot":
            carrotSFX.play();
            break;
        case "cashOut":
            cashOutSFX.play()
            break;
        case "cashOutBig":
            cashOutBigSFX.play()
    }
}


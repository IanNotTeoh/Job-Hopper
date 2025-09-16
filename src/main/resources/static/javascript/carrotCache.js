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

async function handleTileClick(btn, buttonNumber) {
    lockGrid(true);

    try {
        const win = Math.random() < 0.5;

        btn.classList.add('revealed', win ? 'reveal-win' : 'reveal-lose');
        btn.textContent = '';
        btn.setAttribute('aria-pressed', 'true');
        btn.disabled = true;
    } finally {
        lockGrid(false);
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
    navbarPointDisplay.textContent = pointValue.toFixed(2);
    pointBalance.textContent = pointValue.toFixed(2);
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

    const FORMAT_ERROR_MSG = "Your wager must be at least one point and can have up to two decimal places.";
    const MAX_WAGER_ERROR_MSG = "Your wager cannot exceed the maximum wager limit of 999,999,999,999,999.99";
    const EXCEED_BALANCE_ERROR_MSG = "Your wager must not exceed your current balance.";
    const INSUFFICIENT_TICKETS_ERROR_MSG = "You must have at least 1 ticket to place a wager.";
    const validWagerRegex = /^\d+(?:\.\d{1,2})?$/.test(rawWagerText); // digits only, and optionally 1–2 dp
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

    if (!(Number.isFinite(ticketBalanceValue) && ticketBalanceValue >= 1)) {
        pushUniqueErrorMsg(INSUFFICIENT_TICKETS_ERROR_MSG);
    }
    return errors;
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
    console.log(ratio);
    if (ratio >= 70) {
        new bootstrap.Modal(document.getElementById('confirmHighWagerModal')).show();
    }
    else {
        submitRequest();
    }
})

document.getElementById('confirmHighWager').addEventListener('click', async () => {
    submitRequest();
});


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

        if (!res.ok) {
            betButton.disabled = false;
            showCarrotCacheError(carrotCacheWagerResponse.errorMessage);
        } else {
            updatePointTicketDisplay(carrotCacheWagerResponse.userPointBalance, carrotCacheWagerResponse.userTicketBalance);
            betButton.disabled = false;
        }
    } catch (err) {
        betButton.disabled = false;
        showCarrotCacheError("Network error. Please try again.");
        console.error(err);
    }
}
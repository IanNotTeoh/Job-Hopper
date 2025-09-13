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

function validateCarrotCacheWager(wager) {
    const errors = [];

    if (!isFinite(wager)) {
        errors.push("Your wager must be at least one point and can have up to two decimal places.");
    } else {
        if (wager < 1 || !/^\d+(\.\d{1,2})?$/.test(carrotWagerInput.value)) {
            errors.push("Your wager must be at least one point and can have up to two decimal places.");
        }
    }

    if (!Number.isNaN(wager) && !Number.isSafeInteger(Math.floor(wager))) {
        errors.push("Your wager must not exceed your current balance.");
    }
    return errors;
}

carrotCacheForm.addEventListener('submit', async (event) => {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    event.preventDefault();
    hideCarrotCacheError();

    const wager = Number(carrotWagerInput.value);
    const errors = validateCarrotCacheWager(wager);

    if (errors.length) {
        showCarrotCacheError(errors.join("\n"));
        return;
    }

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
                wagerPoints: wager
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
})


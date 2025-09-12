const grid = document.querySelector('.carrot-cache-grid');

grid.addEventListener('click', async (event) => {
    const clickedButton = event.target.closest('button.hidden-cache-button');
    if (!clickedButton || clickedButton.disabled || clickedButton.classList.contains('revealed')) return;

    const buttonNumber = Number(clickedButton.dataset.number);
    await handleTileClick(clickedButton, buttonNumber);
});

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

function lockGrid(lock) {
    grid.setAttribute('aria-busy', lock ? 'true' : 'false');
    grid.querySelectorAll('.hidden-cache-button').forEach(gridButton => {
        if (!gridButton.classList.contains('revealed')) {
            gridButton.disabled = lock;
        }
    });
}

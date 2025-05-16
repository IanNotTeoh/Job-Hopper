// dropdown toggle provided by chatGPT
document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.getElementById('locationToggle');
    const collapseTarget = document.getElementById('locationSection');
    let isCooldown = false;
    const errorFlag = document.getElementById('locationHasError');

    // Open collapse if there was an error
    if (errorFlag) {
        const bsCollapse = new bootstrap.Collapse(collapseTarget, {
            toggle: false
        });
        bsCollapse.show(); // triggers 'shown.bs.collapse'
        toggle.classList.toggle('expanded');
    }
    toggle.addEventListener('click', () => {
        if (isCooldown) return;
        isCooldown = true;
        setTimeout(() => {
            isCooldown = false;
        }, 400);
        toggle.classList.toggle('expanded');
    });

    collapseTarget.addEventListener('hidden.bs.collapse', () => {
        toggle.classList.remove('expanded');
    });
});
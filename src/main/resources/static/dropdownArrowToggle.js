
// dropdown toggle provided by chatGPT
document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.getElementById('locationToggle');
    const collapseTarget = document.getElementById('locationSection');
    let isCooldown = false;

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
const notifPanels = document.querySelectorAll('.notif-collapse');
const notifToggles = document.querySelectorAll('[data-collapse-group="notif"][data-bs-toggle="collapse"]');

// Auto-collapse all on load for mobile only
window.addEventListener('DOMContentLoaded', () => {
    const isMobile = window.matchMedia('(max-width: 767.98px)').matches; // < md
    if (isMobile) {
        notifPanels.forEach(el => bootstrap.Collapse.getOrCreateInstance(el).hide());
    }
});

// When one opens on mobile, close the others
notifToggles.forEach(btn => {
    btn.addEventListener('click', () => {
        const isMobile = window.matchMedia('(max-width: 767.98px)').matches;
        if (!isMobile) return;
        const target = btn.getAttribute('data-bs-target');
        notifPanels.forEach(el => {
            if ('#' + el.id !== target) {
                bootstrap.Collapse.getOrCreateInstance(el).hide();
            }
        });
    });
});
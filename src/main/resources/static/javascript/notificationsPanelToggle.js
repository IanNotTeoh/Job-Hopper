const notifPanels = document.querySelectorAll('.notif-collapse');
const notifToggles = document.querySelectorAll('[data-collapse-group="notif"][data-bs-toggle="collapse"]');

// Auto-collapse all on load for mobile only
window.addEventListener('DOMContentLoaded', () => {
    const isMobile = window.matchMedia('(max-width: 1399.98px)').matches;
    if (!isMobile) return;
    notifPanels.forEach((el, idx) => {
        const inst = bootstrap.Collapse.getOrCreateInstance(el, { toggle: false });
        if (idx === 0) {
            inst.show();
        } else {
            inst.hide();
        }
    });
    notifToggles.forEach((btn, idx) => setArrow(btn, idx === 0));
});

// When one opens on mobile, close the others
notifToggles.forEach(btn => {
    btn.addEventListener('click', () => {
        const isMobile = window.matchMedia('(max-width: 1399.98px)').matches;
        if (!isMobile) return;
        const target = btn.getAttribute('data-bs-target');
        notifPanels.forEach(el => {
            if ('#' + el.id !== target) {
                bootstrap.Collapse.getOrCreateInstance(el).hide();
            }
        });
    });
});

// Toggle arrow direction - chat-gtp was used to help build this function
document.querySelectorAll('.notif-collapse').forEach(panel => {
    const btn = document.querySelector(`[data-bs-target="#${panel.id}"]`);
    if (!btn) return;
    panel.addEventListener('show.bs.collapse',  () => setArrow(btn, true));
    panel.addEventListener('shown.bs.collapse', () => setArrow(btn, true));
    panel.addEventListener('hide.bs.collapse',  () => setArrow(btn, false));
    panel.addEventListener('hidden.bs.collapse',() => setArrow(btn, false));
});
function setArrow(btn, isOpen) {
    const arrow = btn.querySelector('.arrow');
    if (!arrow) return;
    arrow.textContent = isOpen ? '▴' : '▾';
}
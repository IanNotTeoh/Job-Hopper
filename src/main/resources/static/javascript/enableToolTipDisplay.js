// Made with ChatGPT
document.addEventListener('DOMContentLoaded', function () {
    const tooltipSelector = '[data-bs-toggle="tooltip"]';
    const tooltipElements = document.querySelectorAll(tooltipSelector);
    const isCoarse = window.matchMedia('(pointer: coarse)');
    const instances = new Map(); // element -> Tooltip instance

    function initTooltips(useClick) {
        tooltipElements.forEach(el => {
            // dispose old
            const old = bootstrap.Tooltip.getInstance(el);
            if (old) old.dispose();

            const tip = new bootstrap.Tooltip(el, {
                trigger: useClick ? 'click' : 'hover focus',
                container: 'body'
            });
            instances.set(el, tip);

            // When one opens, close all others
            el.addEventListener('shown.bs.tooltip', () => {
                instances.forEach((otherTip, otherEl) => {
                    if (otherEl !== el) otherTip.hide();
                });
            });
        });
    }

    initTooltips(isCoarse.matches);
    isCoarse.addEventListener('change', e => initTooltips(e.matches));

    // Close all tooltips when tapping/clicking outside
    document.addEventListener('click', (evt) => {
        const trigger = evt.target.closest(tooltipSelector);
        if (!trigger) {
            instances.forEach(t => t.hide());
        }
    });

    // Close all on ESC
    document.addEventListener('keydown', (evt) => {
        if (evt.key === 'Escape') {
            instances.forEach(t => t.hide());
        }
    });

    // Optional: close on scroll (mobile UI polish)
    let closeOnScroll = () => instances.forEach(t => t.hide());
    window.addEventListener('scroll', closeOnScroll, {passive: true});

    // preserve line breaks
    const style = document.createElement('style');
    style.textContent = '.tooltip-inner{white-space:pre-line}';
    document.head.appendChild(style);
});

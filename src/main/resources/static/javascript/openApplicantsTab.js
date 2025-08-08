document.addEventListener('DOMContentLoaded', () => {
    // we check if url has  "#viewApplicants" on its URL
    const hash = window.location.hash;
    if (hash) {
        // Find the tab trigger by its id or href
        const triggerTab = document.querySelector('[data-bs-target="#viewApplicants"]');

        if (triggerTab) {
            //  we are using js boostrap to switch the tabs
            const tab = new bootstrap.Tab(triggerTab);
            tab.show();
        }

    }
})
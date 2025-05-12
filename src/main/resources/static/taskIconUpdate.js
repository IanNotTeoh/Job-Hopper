// This was created with the help of ChatGPT
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.icon-option').forEach(function (icon) {
        icon.addEventListener('click', function () {
            const selectedIcon = this.getAttribute('data-icon');
            const form = this.closest('form');
            const hiddenInput = form.querySelector('input[name="iconClass"]');

            hiddenInput.value = selectedIcon;

            const activeTab = document.querySelector('.nav-link.active').getAttribute('id');
            localStorage.setItem('activeTab', activeTab);

            form.submit();
        });
    });

    // Makes sure to keep the Tasks tab open upon icon selection
    const activeTab = localStorage.getItem('activeTab');
    if (activeTab) {
        const tab = document.getElementById(activeTab);
        if (tab) {
            tab.click();
            localStorage.removeItem('activeTab');
        }
    }
});
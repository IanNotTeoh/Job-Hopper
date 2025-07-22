// this code was done with the help of chatGpt
let wasTransition = false
const urlPrefix = document.head.getAttribute('data-context-path') || ""

document.addEventListener('DOMContentLoaded', function () {
    let selectedIcon = null;
    // get selected icon once click
    document.querySelectorAll('.icon-option').forEach(icon => {
        icon.addEventListener('click', function () {
            const form = this.closest('form');
            const jobId = form.querySelector('input[name="jobId"]').value;

            // highlight selected icon
            form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));
            this.classList.add('selected');
            selectedIcon = this.getAttribute('data-icon');
            // make submit button visible after user clicks an icon
            const submitBtn = document.getElementById("submit-" + jobId);
            if (submitBtn) {
                submitBtn.style.visibility = 'visible';
            }
        });
    });
//RESET
    document.querySelectorAll('.defaultIconBtn').forEach(button => { // select all default buttons
        button.addEventListener('click', function () {
            const jobId = this.getAttribute('data-job-id');
            const dropdownMenu = document.getElementById('iconSelector-' + jobId);
            const form = dropdownMenu?.querySelector('form'); //  here we
            // get the <form > element
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            const actionUrl = form.getAttribute('action');
            console.log("deleting job icon url" + actionUrl);

            const resetIcon = "bi-hammer";

            const formData = new FormData();
            formData.append('jobId', jobId);
            formData.append('iconClass', resetIcon);
            formData.append('_csrf', csrfToken);

            fetch(actionUrl, {
                method: 'POST',
                body: formData,
            }).then(response => {
                if (response.ok) {
                    document.getElementById("currentIcon-" + jobId).className = "bi " + resetIcon + " ps-2"; // dynamically reset icon

                    const toggleBtn = document.getElementById('iconContainer-' + jobId); // directly select by ID
                    if (toggleBtn) {
                        const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn) || new bootstrap.Dropdown(toggleBtn);
                        bsDropdown.hide();
                        button.classList.remove('manual-hover');
                    }
                    const plusBtn = document.getElementById('plusBtn-' + jobId);
                    plusBtn.style.visibility = 'visible';
                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected')); // remove icon from selected
                    const iconButton = document.getElementById('iconContainer-' + jobId);
                    if (iconButton) {
                        iconButton.removeAttribute("data-bs-toggle");
                        iconButton.classList.remove('manual-hover');
                        iconButton.classList.add('no-hover');
                        const oldInstance = bootstrap.Dropdown.getInstance(iconButton);
                        if (oldInstance) oldInstance.dispose();
                    }
                    const submitButton = document.getElementById("submit-" + jobId); // hide submite
                    if (submitButton) submitButton.style.visibility = 'hidden';
                    selectedIcon = null;
                    if (wasTransition) {
                        wasTransition = false;
                    }
                } else {
                    alert("Error resetting icon.");
                }
            }).catch(err => console.error("Reset failed", err));
        });
    });

    // SUBMIT
    document.querySelectorAll('.submitIconBtn').forEach(button => {
        button.addEventListener('click', function () {
            const jobId = this.id.split('submit-')[1];
            const dropdownMenu = document.getElementById('iconSelector-' + jobId);
            const form = dropdownMenu?.querySelector('form');
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            console.log(urlPrefix.split(","))
            const actionUrl = form.getAttribute('action');
            console.log("submitting job icon url" + actionUrl);

            const formData = new FormData();
            formData.append('jobId', jobId);
            formData.append('iconClass', selectedIcon);
            formData.append('_csrf', csrfToken);

            fetch(actionUrl, {
                method: 'POST',
                body: formData,
            }).then(response => {
                if (response.ok) {
                    document.getElementById("currentIcon-" + jobId).className = "bi " + selectedIcon;

                    const toggleBtn = document.getElementById('iconContainer-' + jobId); // directly select by ID
                    if (toggleBtn) {
                        const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn) || new bootstrap.Dropdown(toggleBtn);
                        bsDropdown.hide();
                        button.classList.remove('manual-hover');
                    }
                    const plusBtn = document.getElementById('plusBtn-' + jobId);
                    plusBtn.style.visibility = 'hidden';

                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));

                    this.style.visibility = 'hidden';
                    selectedIcon = null;

                    const iconButton = document.getElementById('iconContainer-' + jobId);
                    if (iconButton) {
                        iconButton.setAttribute("data-bs-toggle", "dropdown");
                        iconButton.classList.remove('no-hover');
                        iconButton.classList.add('manual-hover');

                        const oldInstance = bootstrap.Dropdown.getInstance(iconButton);
                        if (oldInstance) oldInstance.dispose();
                        if (!wasTransition) {
                            iconButton.click();
                            wasTransition = true;
                        }
                    }
                } else {
                    alert("Error submitting icon update.");
                }
            }).catch(err => console.error("Submit failed", err));
        });
    });
});

//  CLEAN UP ON OUTSIDE CLICK
document.addEventListener('click', function (event) {
    document.querySelectorAll('.dropdown-menu').forEach(menu => {
        if (!menu.contains(event.target) && !menu.previousElementSibling.contains(event.target)) {
            const bsDropdown = bootstrap.Dropdown.getInstance(menu.previousElementSibling);
            if (bsDropdown) bsDropdown.hide();

            // clear selected icon
            const form = menu.querySelector('form');
            if (form) {
                form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));
                const actionButtons = form.closest('.icon-submit-actions');
                if (actionButtons) actionButtons.style.visibility = 'hidden';
                const jobIdInput = form.querySelector('input[name="jobId"]');
                if (!jobIdInput) return;
                const jobId = jobIdInput.value;
                const submitButton = document.getElementById("submit-" + jobId);
                if (submitButton) submitButton.style.visibility = 'hidden';
            }
        }
    });
});
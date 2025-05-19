// this code was done with the help of chatGpt
let wasTransition = false
const urlPrefix = document.head.getAttribute('data-context-path') || ""

document.addEventListener('DOMContentLoaded', function () {
    let selectedIcon = null;
    // get selected icon once click
    document.querySelectorAll('.icon-option').forEach(icon => {
        icon.addEventListener('click', function () {
            const form = this.closest('form');
            const taskId = form.querySelector('input[name="taskId"]').value;

            // highlight selected icon
            form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));
            this.classList.add('selected');
            selectedIcon = this.getAttribute('data-icon');
            // make submit button visible after user clicks an icon
            const submitBtn = document.getElementById("submit-" + taskId);
            if (submitBtn) {
                submitBtn.style.visibility = 'visible';
            }
        });
    });
//RESET
    document.querySelectorAll('.defaultIconBtn').forEach(button => { // select all default buttons
        button.addEventListener('click', function () {
            const taskId = this.getAttribute('data-task-id');
            const dropdownMenu = document.getElementById('iconSelector-' + taskId);
            const form = dropdownMenu?.querySelector('form'); //  here we
            // get the <form > element
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            const actionUrl = `${urlPrefix}${form.getAttribute('action')}`;
            console.log("deleting task icon url" + actionUrl);

            const resetIcon = "bi-hammer";

            const formData = new FormData();
            formData.append('taskId', taskId);
            formData.append('iconClass', resetIcon);
            formData.append('_csrf', csrfToken);

            fetch(actionUrl, {
                method: 'POST',
                body: formData,
            }).then(response => {
                if (response.ok) {
                    document.getElementById("currentIcon-" + taskId).className = "bi " + resetIcon + " ps-2"; // dynamically reset icon

                    const toggleBtn = document.getElementById('iconContainer-' + taskId); // directly select by ID
                    if (toggleBtn) {
                        const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn) || new bootstrap.Dropdown(toggleBtn);
                        bsDropdown.hide();
                        button.classList.remove('manual-hover');
                    }
                    const plusBtn = document.getElementById('plusBtn-' + taskId);
                    plusBtn.style.visibility = 'visible';
                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected')); // remove icon from selected
                    const iconButton = document.getElementById('iconContainer-' + taskId);
                    if (iconButton) {
                        iconButton.removeAttribute("data-bs-toggle");
                        iconButton.classList.remove('manual-hover');
                        iconButton.classList.add('no-hover');
                        const oldInstance = bootstrap.Dropdown.getInstance(iconButton);
                        if (oldInstance) oldInstance.dispose();
                    }
                    const submitButton = document.getElementById("submit-" + taskId); // hide submite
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
            const taskId = this.id.split('submit-')[1];
            const dropdownMenu = document.getElementById('iconSelector-' + taskId);
            const form = dropdownMenu?.querySelector('form');
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            const actionUrl = `${urlPrefix}${form.getAttribute('action')}`;
            console.log("submitting task icon url" + actionUrl);

            const formData = new FormData();
            formData.append('taskId', taskId);
            formData.append('iconClass', selectedIcon);
            formData.append('_csrf', csrfToken);

            fetch(actionUrl, {
                method: 'POST',
                body: formData,
            }).then(response => {
                if (response.ok) {
                    document.getElementById("currentIcon-" + taskId).className = "bi " + selectedIcon;

                    const toggleBtn = document.getElementById('iconContainer-' + taskId); // directly select by ID
                    if (toggleBtn) {
                        const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn) || new bootstrap.Dropdown(toggleBtn);
                        bsDropdown.hide();
                        button.classList.remove('manual-hover');
                    }
                    const plusBtn = document.getElementById('plusBtn-' + taskId);
                    console.info(plusBtn)
                    plusBtn.style.visibility = 'hidden';

                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));

                    this.style.visibility = 'hidden';
                    selectedIcon = null;

                    const iconButton = document.getElementById('iconContainer-' + taskId);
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
                const taskId = form.querySelector('input[name="taskId"]').value;
                const submitButton = document.getElementById("submit-" + taskId);

                if (submitButton) submitButton.style.visibility = 'hidden';
            }
        }
    });
});
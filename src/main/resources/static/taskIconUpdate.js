// this code was done with teh help of chatGpt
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
//reset
    document.querySelectorAll('.defaultIconBtn').forEach(button => { // select all default buttons
        button.addEventListener('click', function () {
            const taskId = this.getAttribute('data-task-id');
            const dropdownMenu = document.getElementById('iconSelector-' + taskId);
            const form = dropdownMenu?.querySelector('form'); //  here we
            // get the <form > element
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            const actionUrl = form.getAttribute('action');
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
                    document.getElementById("iconContainer-" + taskId).style.borderStyle= "dotted";

                    const toggleBtn = dropdownMenu.previousElementSibling; // DOM element that appers just before the drop down menu, + button
                    const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn);// this gets the drop-down related to the button we click
                    if (bsDropdown) bsDropdown.hide(); // close drop down

                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected')); // remove icon from selected


                    const submitButton = document.getElementById("submit-" + taskId); // hide submite
                    if (submitButton) submitButton.style.visibility = 'hidden';

                    selectedIcon = null;
                } else {
                    alert("Error resetting icon.");
                }
            }).catch(err => console.error("Reset failed", err));
        });
    });

    // submit
    document.querySelectorAll('.submitIconBtn').forEach(button => {
        button.addEventListener('click', function () {
            const taskId = this.id.split('submit-')[1];
            const dropdownMenu = document.getElementById('iconSelector-' + taskId);
            const form = dropdownMenu?.querySelector('form');
            if (!form) return;

            const csrfToken = form.querySelector('input[name="_csrf"]').value;
            const actionUrl = form.getAttribute('action');

            const formData = new FormData();
            formData.append('taskId', taskId);
            formData.append('iconClass', selectedIcon);
            formData.append('_csrf', csrfToken);

            fetch(actionUrl, {
                method: 'POST',
                body: formData,
            }).then(response => {
                if (response.ok) {
                    document.getElementById("currentIcon-" + taskId).className = "bi " + selectedIcon + " ps-2";
                    document.getElementById("iconContainer-" + taskId).style.borderStyle= "solid";

                    const toggleBtn = dropdownMenu.previousElementSibling;
                    const bsDropdown = bootstrap.Dropdown.getInstance(toggleBtn);
                    if (bsDropdown) bsDropdown.hide();

                    form.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));


                    this.style.visibility = 'hidden';
                    selectedIcon = null;
                } else {
                    alert("Error submitting icon update.");
                }
            }).catch(err => console.error("Submit failed", err));
        });
    });
});
// clean submit and selected icon once we click outside the drop-down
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
// This was created with the help of ChatGPT
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.icon-option').forEach(function (icon) {
        icon.addEventListener('click', function (element) { // when icon is clicked, this function is run
            element.preventDefault(); // Prevent form submission / page reload

            const selectedIcon = this.getAttribute('data-icon'); // Get the selected icon class
            const form = this.closest('form'); // Get the closest <form> around the icon
            const taskId = form.querySelector('input[name="taskId"]').value; // Get task ID
            const csrfToken = form.querySelector('input[name="_csrf"]').value; // Get CSRF token
            const actionUrl = form.getAttribute('action'); // Get form action URL
            console.log("Updating ID:", "currentIcon-" + taskId);
            console.log("New class:", "bi " + selectedIcon);



            // AJAX Request
            fetch(actionUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-TOKEN': csrfToken
                },
                body: new URLSearchParams({
                    taskId: taskId,
                    iconClass: selectedIcon
                })
            })

                .then(response => {
                    if (!response.ok) throw new Error("Failed to update icon");
                    if (response.status === 200) {
                        document.getElementById("currentIcon-" + taskId).className = "bi " + selectedIcon + ' ms-2';// replace icon
                    }
                    return response.text();
                })
                .then(message => { // Shows the user which icon is currently active/selected.
                    document.querySelectorAll('.icon-option').forEach(i => i.classList.remove('selected'));
                    this.classList.add('selected');
                    console.log("Icon updated:", message);
                })
                .catch(error => {
                    console.error("Update failed:", error);
                });
        });
    });

    // To keep the same tab open after the page reloads
    const activeTab = localStorage.getItem('activeTab');
    if (activeTab) {
        const tab = document.getElementById(activeTab);
        if (tab) {
            tab.click();
            localStorage.removeItem('activeTab');
        }
    }
});

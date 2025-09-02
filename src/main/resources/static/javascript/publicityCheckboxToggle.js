document.addEventListener("DOMContentLoaded", function () {
    const checkbox = document.getElementById('recordPublicCheckbox');
    const label = document.getElementById('switchLabel');
    if (!checkbox || !label) return;

    // Get data attributes from html
    const userId = checkbox.getAttribute("data-user-id");
    const recordId = checkbox.getAttribute("data-record-id");



    // Grab CSRF stuff to get past security and allow POST request:
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute("content");
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute("content");
    const prefix = document.head.getAttribute('data-context-path') || "";
    const updateLabel = () => {
        if (checkbox.checked) {
            label.textContent = 'Public';
            label.style.color = 'var(--PRIMARY)';
        } else {
            label.textContent = 'Private';
            label.style.color = 'var(--DANGER)';
        }
    };
    checkbox.addEventListener("change", function () {
        const previousState = !checkbox.checked;
        const url = `${prefix}/renovation/${userId}/view/${recordId}/publicity`;
        console.log("toggle publicity url: " + url);
        fetch(url, {
            method: 'POST',
            headers: {
                [csrfHeader]: csrfToken
            }
        }).then(res => res.json().then(data => {
            if (res.ok) {
                updateLabel();
            } else {
                checkbox.checked = previousState
                updateLabel();
                console.log("something went wrong toggle publicity: ", data)
            }
        })).catch(error => {
            alert("An error occurred while trying to change state of you record. Please" +
                " try Later");
        });
    })
});

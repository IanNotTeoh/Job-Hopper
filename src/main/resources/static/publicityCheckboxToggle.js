document.addEventListener("DOMContentLoaded", function () {
    const checkbox = document.getElementById("recordPublicCheckbox");
    if (!checkbox) return;

    // Get data attributes from html
    const userId = checkbox.getAttribute("data-user-id");
    const recordId = checkbox.getAttribute("data-record-id");

    // Grab CSRF stuff to get past security and allow POST request:
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute("content");
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute("content");
    const prefix = document.getElementById('data-context-path') || "";
    checkbox.addEventListener("change", function () {
        const url = `${prefix}/renovation/${userId}/view/${recordId}/publicity`;
        fetch(url, {
            method: 'POST',
            headers: {
                [csrfHeader]: csrfToken
            }
        })
    });
});

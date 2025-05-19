// Handling of search box in navBar

const urlPrefix = document.head.getAttribute('data-context-path') || "";

// Function to handle search submission
function submitSearch() {
    // Get the userId dynamically from your server-side context or JS
    const userId = document.getElementById('currentUserId').dataset.userId;

    // Get the search term from the input field
    const searchTerm = document.getElementById('searchBox').value;

    // Decide the page number (hardcoded to 0 because of indexing, but visually represented as 1)
    const pageNo = 0;

    // Redirect to the URL (like a form submission)
    window.location.href = `${urlPrefix}/renovation/search/${userId}?pageNo=${pageNo}&searchString=${searchTerm}`;
}

document.addEventListener('DOMContentLoaded', function () { // ensures script runs after DOM loads
    // Listen for the Enter key press in the search input field
    document.getElementById('searchBox').addEventListener('keydown', function (e) {
        // Check if the Enter key (key code 13) was pressed
        if (e.key === 'Enter') {
            // Prevent the default form submission behavior (if any)
            e.preventDefault();
            // Trigger the search submission
            submitSearch();
        }
    });
});
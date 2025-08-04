window.submitSearch = function () {
    const userId = document.getElementById('currentUserId')?.dataset.userId;
    const searchTerm = document.getElementById('searchBox')?.value;
    const pageNo = 0;
    const urlPrefix = document.head.getAttribute('data-context-path') || "";

    if (userId && searchTerm != null) {
        window.location.href = `${urlPrefix}/renovation/search/${userId}?pageNo=${pageNo}&searchString=${encodeURIComponent(searchTerm)}`;
    }
};

document.addEventListener("DOMContentLoaded", function () {
    const searchBox = document.getElementById("searchBox");
    searchBox.addEventListener("keydown", function(event) {
        if (event.key === "Enter") {
            event.preventDefault();
            submitSearch();
        }
    });
});
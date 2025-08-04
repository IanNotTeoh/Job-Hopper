window.submitSearch = function () {
    const searchTerm = document.getElementById('searchBox')?.value;
    const pageNo = 0;
    const urlPrefix = document.head.getAttribute('data-context-path') || "";

    if (searchTerm != null) {
        console.log(searchTerm);
        window.location.href = `${urlPrefix}/main?pageNo=${pageNo}&searchString=${encodeURIComponent(searchTerm)}`;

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
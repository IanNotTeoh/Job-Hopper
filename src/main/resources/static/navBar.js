document.addEventListener("DOMContentLoaded", function () {
    const renovationEntries = document.querySelectorAll(".renovation-entry");

    renovationEntries.forEach(entry => {
        const nameLink = entry.querySelector(".renovation-name");
        const actionsBox = entry.querySelector(".renovation-actions-box");

        nameLink.addEventListener("click", function (e) {
            e.preventDefault();
            e.stopPropagation();

            document.querySelectorAll(".renovation-actions-box").forEach(box => {
                if (box !== actionsBox) {
                    box.style.display = "none";
                }
            });
            actionsBox.style.display = actionsBox.style.display === "block" ? "none" : "block";
        });
    });

    // Click outside to close any open box
    document.addEventListener("click", function (e) {
        if (!e.target.closest('.renovation-entry')) {
            document.querySelectorAll(".renovation-actions-box").forEach(box => {
                box.style.display = "none";
            });
        }
    });
});

document.addEventListener("DOMContentLoaded", function () {
    let dropdowns = document.querySelectorAll(".dropdown-submenu .dropdown-toggle");
    dropdowns.forEach(toggle => {
        toggle.addEventListener("click", function (e) {
            e.preventDefault();
            e.stopPropagation();
// close all other drop down that is not teh one click
            document.querySelectorAll(".dropdown-submenu .dropdown-menu.show").forEach(menu => {
                if (menu !== this.nextElementSibling) {
                    menu.classList.remove("show");
                }
            });

            let submenu = this.nextElementSibling;
            if (submenu) {
                submenu.classList.toggle("show");
            }
        });
    });

    // Close dropdown if clicked outside
    document.addEventListener("click", function () {
        document.querySelectorAll(".dropdown-submenu .dropdown-menu.show").forEach(menu => {
            menu.classList.remove("show");
        });
    });
});
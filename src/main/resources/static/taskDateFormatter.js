document.addEventListener("DOMContentLoaded", function () {
    const form = document.getElementById("taskForm");
    const visibleDate = document.getElementById("taskDate");
    const hiddenDate = document.getElementById("formattedDate");

    if (form && visibleDate && hiddenDate) {
        form.addEventListener("submit", function () {
            if (visibleDate.value && visibleDate.value.includes("-")) {
                const [year, month, day] = visibleDate.value.split("-");
                const formatted = `${day}/${month}/${year}`;
                hiddenDate.value = formatted;
                console.log(" Submitting formatted date:", formatted);
            }
        });
    } else {
        console.error("One or more form elements not found");
    }
});

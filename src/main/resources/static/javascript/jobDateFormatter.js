document.addEventListener("DOMContentLoaded", () => {
    const visibleDate = document.getElementById("jobDate");
    const hiddenDate = document.getElementById("hiddenDate");

    if (visibleDate && hiddenDate) {
        hiddenDate.addEventListener("change", () => {
            const selectedDate = hiddenDate.value;
            if (selectedDate) {
                const [year, month, day] = selectedDate.split("-");
                visibleDate.value = `${day}/${month}/${year}`;
            } else {
                visibleDate.value = "";
            }
        });
    }
});
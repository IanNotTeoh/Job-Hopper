document.addEventListener("DOMContentLoaded", () => {
    const visibleDate = document.getElementById("jobDate");
    const hiddenDate = document.getElementById("hiddenDate");

    if (visibleDate && hiddenDate) {
        const synchronizeDate = () => {
            const selectedDate = hiddenDate.value;
            if (selectedDate) {
                const [year, month, day] = selectedDate.split("-");
                visibleDate.value = `${day}/${month}/${year}`;
            } else {
                visibleDate.value = "";
            }
        };

        hiddenDate.addEventListener("input", synchronizeDate);
        hiddenDate.addEventListener("change", synchronizeDate);
    }
});
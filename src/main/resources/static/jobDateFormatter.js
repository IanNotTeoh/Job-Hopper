document.addEventListener("DOMContentLoaded", () => {
    const visibleDate = document.getElementById("jobDate");
    const hiddenDate = document.getElementById("hiddenDate");

    hiddenDate.addEventListener("change", () => {
        const [year , month ,day] = hiddenDate.value.split("-");
        if (year && month && day) {
            visibleDate.value=`${day}/${month}/${year}`;}
        visibleDate.focus();
    })})

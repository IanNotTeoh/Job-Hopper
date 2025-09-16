document.addEventListener("DOMContentLoaded", () => {
    const range = document.getElementById("rollThresholdRange");
    const rangeValue = document.getElementById("rangeValue");
    const winChanceValue = document.getElementById("winChanceValue");

    function updateLabels() {
        rangeValue.textContent = range.value;
        winChanceValue.textContent = range.value + "%";
    }

    function updateColour() {
        const value = (range.value - range.min) / (range.max - range.min) * 100;
        range.style.setProperty('--track-fill',
            `linear-gradient(to right, var(--CASINO-MUTED) ${value}%, var(--CASINO-GOLD) ${value}%)`);
        rangeValue.textContent = range.value;
    }

    updateColour();
    range.addEventListener("input", updateColour)
    range.addEventListener("input", updateLabels)
});
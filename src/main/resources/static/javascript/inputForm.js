// <!-- Source on how to get text input field: https://stackoverflow.com/questions/11563638/how-do-i-get-the-value-of-text-input-field-using-javascript -->
function checkInput(inputElement, requiredTextId) {
    var requiredText = document.getElementById(requiredTextId);
    if (inputElement.value.trim() !== "") {
        requiredText.style.display = "none";
    } else {
        requiredText.style.display = "inline"; //  show required * again if empty input
    }
}
document.addEventListener("DOMContentLoaded", function () {
    descriptionCount();
})

function descriptionCount(maxLimit) {
    console.log("fgdgs")
    const counter = document.getElementById("counter");
    const description = document.getElementById("description");
    const maxValue = document.getElementById("maxValue");
    const numberOfWords = [...description.value.normalize("NFC")].length.toString();
    counter.textContent = [...description.value.normalize("NFC")].length.toString();
    if (numberOfWords > maxLimit) {
        counter.style.color = "red";
        maxValue.style.color = "red";
    } else {
        counter.style.color = "black";
        maxValue.style.color = "black";
    }
}

// <!-- Source on how to get text input field: https://stackoverflow.com/questions/11563638/how-do-i-get-the-value-of-text-input-field-using-javascript -->
function checkInput(inputElement, requiredTextId) {
    var requiredText = document.getElementById(requiredTextId);
    if (inputElement.value.trim() !== "") {
        requiredText.style.display = "none";
    } else {
        requiredText.style.display = "inline"; //  show required * again if empty input
    }
}

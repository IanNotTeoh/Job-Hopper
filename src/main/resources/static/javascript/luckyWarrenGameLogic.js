document.addEventListener("DOMContentLoaded", function() {
    const buttonContainer = document.getElementById("kenoGrid");
    console.log(buttonContainer);

    const selectedButtons = new Set();
    const MAXSELECTIONNUMBER = 10;

    buttonContainer.addEventListener('click', (event) => {
        const clickedButton = event.target.closest(".btn-keno");
        console.log(clickedButton);
        if (!clickedButton) return;

        const buttonNumberString = clickedButton.dataset.number;
        const buttonNumber = Number(buttonNumberString);
        if (!Number.isInteger(buttonNumber) || buttonNumber > 40 || buttonNumber < 1) return;

        if (selectedButtons.size < MAXSELECTIONNUMBER) {

            console.log(buttonNumberString);

            if (!(selectedButtons.has(buttonNumber))) {
                selectedButtons.add(buttonNumber);
                clickedButton.setAttribute("aria-pressed", "true");
                checkMaxSelection(true);
            } else {
                selectedButtons.delete(buttonNumber);
                clickedButton.setAttribute("aria-pressed", "false");
                checkMaxSelection(false);
            }
        } else {
            if (selectedButtons.has(buttonNumber)) {
                selectedButtons.delete(buttonNumber);
                clickedButton.setAttribute("aria-pressed", "false");
                checkMaxSelection(false);
            }
        }

        console.log(selectedButtons);

        function checkMaxSelection(increase) {
            if (selectedButtons.size >= 10 && increase) {
                document.querySelectorAll(".btn-keno").forEach(btn => {
                    const buttonNumber = Number(btn.dataset.number);
                    btn.disabled = !selectedButtons.has(buttonNumber);
                })
            } else if (selectedButtons.size === 9 && !increase) {
                document.querySelectorAll(".btn-keno").forEach(btn => {
                    btn.disabled = false;
                });
            }
        }
    });
});

// function isNumber(str){
//     return !isNaN(str) && str.trim()!= "";
// }
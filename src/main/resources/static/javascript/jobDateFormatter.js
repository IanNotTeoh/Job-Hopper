function parseLittleEndianOrToday(text) {
    const inputString = (text || "").trim();
    const regexMatchArray = inputString.match(/^(\d{1,2})[\/.\-](\d{1,2})[\/.\-](\d{4})$/);
    if (regexMatchArray) {
        const day = Number(regexMatchArray[1]);
        const month = Number(regexMatchArray[2]);
        const year = Number(regexMatchArray[3]);
        const date = new Date(year, month - 1, day);
        if (date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day) {
            return date;
        }
    }
    return new Date();
}

function formatForDateInput(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

document.addEventListener("DOMContentLoaded", () => {
    const visibleDate = document.getElementById("jobDate");
    const hiddenDate = document.getElementById("hiddenDate");

    if (visibleDate && hiddenDate) {
        const syncInputFieldWithHiddenDateValue = () => {
            const selectedDate = hiddenDate.value;
            console.log("hidden date value = " + selectedDate);
            if (selectedDate) {
                const [year, month, day] = selectedDate.split("-");
                visibleDate.value = `${day}/${month}/${year}`;
            } else {
                visibleDate.value = "";
            }
        };

        hiddenDate.addEventListener("input", syncInputFieldWithHiddenDateValue);
        hiddenDate.addEventListener("change", syncInputFieldWithHiddenDateValue);


        window.openDatePicker = () => {
            const prevHiddenDateValue = hiddenDate.value;
            if (!prevHiddenDateValue) {
                // checks to see if the hidden value is empty (caused by clear or the user placing invalid text) if so,
                // attempt to parse the user input to a date, else temporarily sets it to today's date
                hiddenDate.value = formatForDateInput(parseLittleEndianOrToday(visibleDate.value));
            }
            hiddenDate.focus({preventScroll: true});
            hiddenDate.showPicker?.();

            const onDatePickerClose = () => {
                setTimeout(() => {
                    const currentHiddenDateValue = hiddenDate.value;
                    if (currentHiddenDateValue !== prevHiddenDateValue) { // either 'Clear' or a 'Date' has been chosen
                        syncInputFieldWithHiddenDateValue();
                    } else if (!prevHiddenDateValue) { // no change? Then set the value back to what it was.
                        hiddenDate.value = prevHiddenDateValue;
                    }
                    window.removeEventListener("pointerdown", onDatePickerClose, true);
                    window.removeEventListener("keydown", onDatePickerClose, true);
                }, 0);
            };
            window.addEventListener("pointerdown", onDatePickerClose, true);
            window.addEventListener("keydown", onDatePickerClose, true);
        };
    }
});
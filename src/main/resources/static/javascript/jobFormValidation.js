function validateJobForm() {
    const jobFormElement = document.getElementById("jobForm");
    console.log(validateJobName());
    console.log(validateJobDescription());
    console.log(validateJobDate());
    if (validateJobName() && validateJobDescription() && validateJobDate()) {
        jobFormElement.submit();
        return true;
    }
    return false;
}

function validateJobName() {
    const jobNameElement = document.getElementById("jobName");
    const jobNameErrorElement = document.getElementById("jobNameError");

    const nameRegexPattern = /^[\p{L}\p{M}\p{Lo}\p{N}\s'’་།\-–་,.]+$/u;

    let jobName = jobNameElement.value.trim();

    if (!(nameRegexPattern.test(jobName) || jobName.length === 0)) {
        handleErrorDisplay(jobNameErrorElement, "Job name cannot be empty and must only" +
            " include letters, numbers, spaces, dots, hyphens or apostrophes");
        return false;
    } else if (jobName.length > 55){
        handleErrorDisplay(jobNameErrorElement, "Job name cannot be longer than 55 characters");
        return false;
    } else {
        handleErrorDisplay(jobNameErrorElement, "");
        return true;
    }
}

function validateJobDescription() {
    const jobDescriptionElement = document.getElementById("description");
    const jobDescriptionErrorElement = document.getElementById("jobDescriptionError");
    let jobDesc = jobDescriptionElement.value.trim();
    if (jobDesc.length === 0) {
        handleErrorDisplay(jobDescriptionErrorElement, "Job description cannot be empty.");
        return false;
    } else if (jobDesc.length > 512) {
        handleErrorDisplay(jobDescriptionErrorElement, "Job description must be 512 characters or less");
        return false;
    } else {
        handleErrorDisplay(jobDescriptionErrorElement, "");
        return true;
    }
}

function validateJobDate() {
    const jobDateElement = document.getElementById("jobDate");
    const jobDateErrorElement = document.getElementById("jobDateError");
    let jobDate = jobDateElement.value.trim();

    const dateRegexWithSlash = /^(\d{1,2})\/(\d{1,2})\/(\d{2,4})$/;
    const dateRegexWithDash = /^(\d{1,2})-(\d{1,2})-(\d{2,4})$/;
    const dateRegexWithDot = /^(\d{1,2})\.(\d{1,2})\.(\d{2,4})$/;

    // Used to correctly offset the date-time comparison, so jobs aren't considered invalid to post on their due date.
    const timeToMidnight = 863999999;

    const separators = [[dateRegexWithSlash, "/"], [dateRegexWithDash, "-"], [dateRegexWithDot, "."]];

    if (jobDate === "") {
        handleErrorDisplay(jobDateErrorElement, "");
        return true;
    }

    for (let i = 0; i < 3; i++) {
        let thisSeparator = separators[i][0];

        if (thisSeparator.test(jobDate)) {
            let splitDate = jobDate.split(separators[i][1]);
            const storedDate = new Date(splitDate[2] + "-" + splitDate[1] + "-" + splitDate[0]);

            if (storedDate.toDateString() !== "Invalid Date") {
                if (Date.parse(storedDate.toDateString()) + timeToMidnight < Date.now()) {
                    handleErrorDisplay(jobDateErrorElement, "Due date must be in the future");
                    return false;
                }
                handleErrorDisplay(jobDateErrorElement, "");
                return true;
            }
        }
    }
    handleErrorDisplay(jobDateErrorElement, "Date is not in valid format (DD/MM/YYYY)");
    return false;
}

function handleErrorDisplay(errorElement, opMessage) {
    if (opMessage.length === 0) {
        errorElement.classList.add("d-none");
    } else {
        errorElement.style.display = "block";
        errorElement.innerText = opMessage;
        errorElement.classList.remove("d-none");
        scrollTo(0, 0);
    }
}
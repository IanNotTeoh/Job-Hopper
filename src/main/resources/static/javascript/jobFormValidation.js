function validateJobForm() {
    const jobFormElement = document.getElementById("jobForm");
    const validName = validateJobName();
    const validDesc = validateJobDescription()
    const validDate = validateJobDate();
    const validLocation = validateJobLocation();

    if (validName && validDesc && validDate && validLocation) {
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
    let errorsList = [];

    if (!nameRegexPattern.test(jobName) || jobName.length === 0) {
        errorsList.push("Job name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes");
    }
    if (jobName.length > 55) {
        errorsList.push("Job name cannot be longer than 55 characters");
    }

    if (errorsList.length) {
        handleErrorDisplay(jobNameErrorElement, errorsList.join("\n"));
        return false;
    }
    handleErrorDisplay(jobNameErrorElement, "");
    return true;
}

function validateJobDescription() {
    const jobDescriptionElement = document.getElementById("description");
    const jobDescriptionErrorElement = document.getElementById("jobDescriptionError");

    let jobDesc = jobDescriptionElement.value.trim();
    let errorsList = [];

    if (jobDesc.length === 0) {
        errorsList.push("Job description cannot be empty.");
    }
    if (jobDesc.length > 512) {
        errorsList.push("Job description must be 512 characters or less");
    }

    if (errorsList.length) {
        handleErrorDisplay(jobDescriptionErrorElement, errorsList.join("\n"));
        return false;
    }
    handleErrorDisplay(jobDescriptionErrorElement, "");
    return true;
}

function validateJobDate() {
    const jobDateElement = document.getElementById("jobDate");
    const jobDateErrorElement = document.getElementById("jobDateError");
    let jobDate = jobDateElement.value.trim();

    const dateRegexWithSlash = /^(\d{1,2})\/(\d{1,2})\/(\d{2,4})$/;
    const dateRegexWithDash = /^(\d{1,2})-(\d{1,2})-(\d{2,4})$/;
    const dateRegexWithDot = /^(\d{1,2})\.(\d{1,2})\.(\d{2,4})$/;
    const separators = [[dateRegexWithSlash, "/"], [dateRegexWithDash, "-"], [dateRegexWithDot, "."]];

    if (jobDate.length === 0) {
        handleErrorDisplay(jobDateErrorElement, "");
        return true;
    }

    for (let i = 0; i < 3; i++) {
        let thisSeparator = separators[i][0];

        if (thisSeparator.test(jobDate)) {
            let splitDate = jobDate.split(separators[i][1]);
            const storedDate = new Date(splitDate[2] + "-" + splitDate[1] + "-" + splitDate[0]);

            if (storedDate.toDateString() !== "Invalid Date") {
                let todayDate = new Date();
                todayDate.setHours(0, 0, 0, 0);
                if (Date.parse(storedDate.toDateString()) < Date.parse(todayDate.toDateString())) {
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

function validateJobLocation() {
    const jobLocationSuburbElement = document.getElementById("suburb");
    const jobLocationCityElement = document.getElementById("city");
    const jobLocationSuburbErrorElement = document.getElementById("locationSuburbError");
    const jobLocationCityErrorElement = document.getElementById("locationCityError");

    let jobLocationSuburb = jobLocationSuburbElement.value.trim();
    let jobLocationCity = jobLocationCityElement.value.trim();

    if (jobLocationSuburb.length === 0 && jobLocationCity.length === 0) {
        handleErrorDisplay(jobLocationCityErrorElement, "");
        handleErrorDisplay(jobLocationSuburbErrorElement, "");
        return true;
    } else {
        let suburbValid = true;
        let cityValid = validateCity(jobLocationCityErrorElement, jobLocationCity)
        if (jobLocationSuburb.length !== 0) {
            suburbValid = validateSuburb(jobLocationSuburbErrorElement, jobLocationSuburb);
        }
        return (suburbValid && cityValid);
    }
}

function validateSuburb(errorElement, suburb) {
    const suburbRegexPattern = /^[\p{L}\p{M}\p{Lo}\s'\-་\p{N}]+$/u;
    let errorsList = [];

    if (suburb.length > 50) {
        errorsList.push("Suburb cannot be longer than 50 characters");
    }
    if (!(suburbRegexPattern.test(suburb))) {
        errorsList.push("Suburb contains invalid characters.");
    }

    if (errorsList.length) {
        handleErrorDisplay(errorElement, errorsList.join("\n"));
        return false;
    }
    handleErrorDisplay(errorElement, "");
    return true;
}

function validateCity(errorElement, city) {
    const cityRegexPattern = /^[\p{L}\p{M}\p{Lo}\s'\\-་\p{N}.]+$/u;
    let errorsList = [];

    if (city.length > 50) {
        errorsList.push("City cannot be longer than 50 characters");
    }
    if (!(cityRegexPattern.test(city))) {
        errorsList.push("City contains invalid characters.");
    }

    if (errorsList.length) {
        handleErrorDisplay(errorElement, errorsList.join("\n"));
        return false;
    }
    handleErrorDisplay(errorElement, "");
    return true
}

// Helper function that handles all the resulting elements of successful/failed validation that are displayed to the user.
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
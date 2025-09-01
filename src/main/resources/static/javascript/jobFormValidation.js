function validateJobForm() {
    const jobFormElement = document.getElementById("jobForm");
    console.log(validateJobName());
    console.log(validateJobDescription());
    console.log(validateJobDate());
    console.log(validateJobLocation());
    if (validateJobName() && validateJobDescription() && validateJobDate() && validateJobLocation()) {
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
    } else if (jobName.length > 55) {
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
    const separators = [[dateRegexWithSlash, "/"], [dateRegexWithDash, "-"], [dateRegexWithDot, "."]];

    // Used to correctly offset the date-time comparison, so jobs aren't considered invalid to post on their due date.
    const timeToMidnight = 863999999;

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

function validateJobLocation() {
    const jobLocationSuburbElement = document.getElementById("suburb");
    const jobLocationCityElement = document.getElementById("city");
    const jobLocationSuburbErrorElement = document.getElementById("locationSuburbError");
    const jobLocationCityErrorElement = document.getElementById("locationCityError");
    let jobLocationSuburb = jobLocationSuburbElement.value.trim();
    let jobLocationCity = jobLocationCityElement.value.trim();

    console.log("event flow: surface");

    console.log(jobLocationSuburb.length);
    console.log(jobLocationCity.length);

    if (jobLocationSuburb.length === 0 && jobLocationCity.length === 0) {
        handleErrorDisplay(jobLocationCityErrorElement, "");
        handleErrorDisplay(jobLocationSuburbErrorElement, "");
        console.log("event flow: empty loc");
        return true;
    } else if (jobLocationSuburb.length !== 0 && jobLocationCity.length === 0) {
        handleErrorDisplay(jobLocationCityErrorElement, "City cannot be empty");
        console.log("event flow: no city");
        return false;
    } else {
        console.log("event flow: separate validations");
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
    if (suburb.length > 50) {
        handleErrorDisplay(errorElement, "Suburb cannot be longer than 50 characters");
        console.log("event flow: suburb too long");
        return false;
    } else if (!(suburbRegexPattern.test(suburb))) {
        handleErrorDisplay(errorElement, "Suburb contains invalid characters.");
        console.log("event flow: suburb invalid");
        return false;
    }
    handleErrorDisplay(errorElement, "");
    console.log("event flow: suburb fine");
    return true;
}

function validateCity(errorElement, city) {
    const cityRegexPattern = /^[\p{L}\p{M}\p{Lo}\s'\\-་\p{N}.]+$/u;
    if (city.length > 50) {
        handleErrorDisplay(errorElement, "City cannot be longer than 50 characters");
        console.log("event flow: city too long");
        return false;
    } else if (!(cityRegexPattern.test(city))) {
        handleErrorDisplay(errorElement, "City contains invalid characters.");
        console.log("event flow: city invalid");
        return false;
    }
    handleErrorDisplay(errorElement, "");
    console.log("event flow: city fine");
    return true;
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
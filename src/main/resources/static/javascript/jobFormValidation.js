function validateJobForm() {
    console.log(validateJobName());
    console.log(validateJobDescription());
    console.log(validateJobDate());
    return validateJobName() && validateJobDescription() && validateJobDate();
}

function validateJobName() {
    const jobNameElement = document.getElementById("jobName");
    const jobNameErrorElement = document.getElementById("jobNameError");

    const nameRegexPattern = /^[\p{L}\p{M}\p{Lo}\p{N}\s'’་།\-–་,.]+$/u;

    let jobName = jobNameElement.value.trim();

    if (!(nameRegexPattern.test(jobName) || jobName.length === 0)) {
        jobNameErrorElement.style.display = "block";
        jobNameErrorElement.innerText = "Job name cannot be empty and must only" +
            " include letters, numbers, spaces, dots, hyphens or apostrophes"
        return false;
    } else if (jobName.length > 55){
        jobNameErrorElement.style.display = "block";
        jobNameErrorElement.innerHTML = "Job name cannot be longer than 55 characters"
        return false;
    } else {
        return true;
    }
}

function validateJobDescription() {
    const jobDescriptionElement = document.getElementById("description");
    const jobDescriptionErrorElement = document.getElementById("jobDescriptionError");
    let jobDesc = jobDescriptionElement.value.trim();

    if(jobDesc.length === 0) {
        jobDescriptionErrorElement.style.display = "block";
        jobDescriptionErrorElement.innerText = "Job description cannot be empty.";
        return false;
    } else if (jobDesc > 512) {
        jobDescriptionErrorElement.style.display = "block";
        jobDescriptionErrorElement.innerText = "Job description must be 512 characters or less";
        return false;
    } else {
        return true;
    }
}

function validateJobDate() {
    const jobDateElement = document.getElementById("jobDate");
    const jobDateErrorElement = document.getElementById("jobDateError");
    let jobDate = jobDateElement.value.trim();

    console.log(jobDate);
    return true;
}
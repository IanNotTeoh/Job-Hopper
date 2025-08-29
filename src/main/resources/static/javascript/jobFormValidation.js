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
        jobNameErrorElement.style.display = "block";
        jobNameErrorElement.innerText = "Job name cannot be empty and must only" +
            " include letters, numbers, spaces, dots, hyphens or apostrophes"
        jobNameErrorElement.classList.remove("d-none");
        scrollTo(0,0);
        return false;
    } else if (jobName.length > 55){
        jobNameErrorElement.style.display = "block";
        jobNameErrorElement.innerHTML = "Job name cannot be longer than 55 characters"
        jobNameErrorElement.classList.remove("d-none");
        scrollTo(0, 0);
        return false;
    } else {
        jobNameErrorElement.classList.add("d-none");
        return true;
    }
}

function validateJobDescription() {
    const jobDescriptionElement = document.getElementById("description");
    const jobDescriptionErrorElement = document.getElementById("jobDescriptionError");
    let jobDesc = jobDescriptionElement.value.trim();
    if (jobDesc.length === 0) {
        jobDescriptionErrorElement.style.display = "block";
        jobDescriptionErrorElement.innerText = "Job description cannot be empty.";
        jobDescriptionErrorElement.classList.remove("d-none");
        scrollTo(0, 0);
        return false;
    } else if (jobDesc.length > 512) {
        jobDescriptionErrorElement.style.display = "block";
        jobDescriptionErrorElement.innerText = "Job description must be 512 characters or less";
        jobDescriptionErrorElement.classList.remove("d-none");
        scrollTo(0, 0);
        return false;
    } else {
        jobDescriptionErrorElement.classList.add("d-none");
        return true;
    }
}

function validateJobDate() {
    const jobDateElement = document.getElementById("jobDate");
    const jobDateErrorElement = document.getElementById("jobDateError");
    let jobDate = jobDateElement.value.trim();

    console.log(jobDate);
    if (jobDate === "") {
        return true;
    }
    
}
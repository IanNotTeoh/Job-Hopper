document.addEventListener('DOMContentLoaded', () => {
    const submitButton = document.getElementById('submitApplicationBtn');
    const applicationMessage = document.getElementById('description');
    const clientErrorMessage = document.getElementById('jobApplicationMessageError');
    const clientErrorBox = document.getElementById('clientSideApplicationError');
    const prefix = document.head.getAttribute('data-context-path') || "";
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;

    submitButton.addEventListener("click", function () {
        const jobId = submitButton.getAttribute('data-job-id');
        const userId = submitButton.getAttribute("data-user-id");
        const message = applicationMessage.value;
        const numberOfWords = [...message.normalize("NFC")].length.toString();
        if (numberOfWords > 150) {
            clientErrorBox.classList.remove('d-none');
            clientErrorMessage.textContent = "Job application message must not exceed 150 characters.";
            return;
        } else {
            clientErrorBox.classList.add('d-none');
            clientErrorMessage.textContent = '';
        }
        submitButton.disabled = true;

        fetch(`${prefix}/job/${jobId}/application/${userId}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded",
                [header]: token
            },
            body: new URLSearchParams({messageApplication: message})
        }).then(res => res.json()).then(data => {
            clientErrorBox.classList.add('d-none');
            clientErrorMessage.textContent = '';

            if (data.redirect) {
                let target = data.redirect.replace("redirect:", "");
                window.location.href = prefix + target;
                return;
            }
            if (data.errors) {
                clientErrorBox.classList.remove('d-none');
                clientErrorMessage.textContent = Object.values(data.errors).join(', ');
                submitButton.disabled = false;
                return;
            }
            if (data.success) {
                const modal = bootstrap.Modal.getInstance(document.getElementById('ApplicationModal'));
                if (modal) modal.hide();
                location.reload();
            }
        })
            .catch(err => {
                console.error("Application Submission Error:", err);
                alert("Application submission failed. Please try again later.");
                submitButton.disabled = false;
            });
    });
});


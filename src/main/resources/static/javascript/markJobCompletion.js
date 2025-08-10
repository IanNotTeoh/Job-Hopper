// Modal handling for the Job Completion Modal, using the handling method from deleteRenovation.js.

document.addEventListener("DOMContentLoaded", function () {
    const deleteModal = document.getElementById('completeJobModal');

    deleteModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const jobId = trigger.getAttribute('data-jobid');
        const completeForm = document.getElementById('completeJobForm');
        const prefix = document.head.getAttribute('data-context-path') || "";
        const thisActionUrl = `${prefix}/job/complete/${userId}/${jobId}`;
        completeForm.setAttribute('action', thisActionUrl);
        console.log("this is where the thing:")
        console.log(thisActionUrl.toString());
    });
});
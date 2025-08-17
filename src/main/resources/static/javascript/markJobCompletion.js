// Modal handling for the Job Completion Modal, using the handling method from deleteRenovation.js.

document.addEventListener("DOMContentLoaded", function () {
    const completeModal = document.getElementById('completeJobModal');

    completeModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const jobId = trigger.getAttribute('data-jobid');
        const completeForm = document.getElementById('completeJobForm');
        const prefix = document.head.getAttribute('data-context-path') || "";
        const base   = `${prefix}/job/complete/${userId}/${jobId}`;

        // keep search params if they are present (user navigated from search page), set to URL, otherwise keep base URL
        const current = new URLSearchParams(window.location.search);
        const keep = new URLSearchParams();
        ["fromSearch","pageNo","pageSize","searchString"].forEach(param => {
            if (current.has(param) && current.get(param) !== "") {
                keep.set(param, current.get(param));
            }
        });

        completeForm.setAttribute('action', keep.toString() ? `${base}?${keep}` : base);
    });
});
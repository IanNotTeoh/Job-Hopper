// Handling delete renovation modal

document.addEventListener("DOMContentLoaded", function () {
    const deleteModal = document.getElementById('deleteModal');

    deleteModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const recordId = trigger.getAttribute('data-id');
        const deleteForm = document.getElementById('deleteForm');
        const prefix = document.head.getAttribute('data-context-path') || "";
        const actionUrl = `${prefix}/renovation/${userId}/delete/${recordId}`;
        deleteForm.setAttribute('action', actionUrl);
    });
});
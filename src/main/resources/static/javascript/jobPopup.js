document.addEventListener('DOMContentLoaded', () => {
    const cfg = document.body.dataset;
    const displayConfirmation = cfg.displayConfirmation === 'true';
    const repopulateFields = cfg.repopulateFields === 'true';
    const postJobConfirmModal = new bootstrap.Modal(
        document.getElementById('PostJobConfirm')
    );
    if (displayConfirmation) {
        postJobConfirmModal.show();
    }
    if (repopulateFields) {
        new bootstrap.Modal(
            document.getElementById('PostJob')
        ).show();
    }
    const cancelBtn = document.getElementById('cancelConfirmationBtn');
    if (cancelBtn) {
        cancelBtn.addEventListener('click', () => {
            postJobConfirmModal.hide();
        });
    }
});
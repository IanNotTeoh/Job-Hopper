document.addEventListener('DOMContentLoaded', () => {
    const cfg = document.body.dataset;
    const displayConfirmation = cfg.displayConfirmation === 'true';
    const repopulateFields  = cfg.repopulateFields  === 'true';

    if (displayConfirmation) {
        new bootstrap.Modal(
            document.getElementById('PostJobConfirm')
        ).show();
    }
    if (repopulateFields) {
        new bootstrap.Modal(
            document.getElementById('PostJob')
        ).show();
    }
});
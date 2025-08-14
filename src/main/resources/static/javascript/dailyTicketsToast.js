window.addEventListener('load', function () {
    const url = new URL(window.location.href);
    const justAwarded = url.searchParams.get('justAwarded');
    if (justAwarded === '1') {
        const showTicketToast = document.getElementById('dailyTicketsToast');
        const newTicketToast = new bootstrap.Toast(showTicketToast);
        if (showTicketToast && window.bootstrap?.Toast) {
            newTicketToast.show();
        }
        // removes indication that daily tickets have been awarded so that it doesn't show on refresh
        url.searchParams.delete('justAwarded');
        history.replaceState({}, '', url);
    }
});
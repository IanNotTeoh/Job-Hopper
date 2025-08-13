window.addEventListener('load', function () {
    var url = new URL(window.location.href);
    if (url.searchParams.get('justAwarded') === '1') {
        var ticketToast = document.getElementById('dailyTicketsToast');
        if (ticketToast && window.bootstrap?.Toast) new bootstrap.Toast(ticketToast).show();

        // removes indication that daily tickets have been awarded so that it doesn't show on refresh
        url.searchParams.delete('justAwarded');
        history.replaceState(null, '', url);
    }
});
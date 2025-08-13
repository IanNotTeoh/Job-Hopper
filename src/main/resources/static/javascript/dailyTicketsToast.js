window.addEventListener('load', function () {
    var url = new URL(window.location.href);
    if (url.searchParams.get('justAwarded') === '1') {
        var ticketToast = document.getElementById('dailyTicketsToast');
        if (el && window.bootstrap?.Toast) new bootstrap.Toast(ticketToast).show();

        // removes indication that daily tickets have been awarded so that it doesnt show on refresh
        url.searchParams.delete('justAwarded');
        history.replaceState(null, '', url);
    }
});
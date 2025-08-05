document.addEventListener('DOMContentLoaded', function() {
    let shouldConnect = document.body.dataset.justLoggedIn;

    if (shouldConnect === 'true') {
        const socket = new SockJS('ws');
        const stompClient = Stomp.over(socket);

        stompClient.connect({}, function (frame) {
            console.log('Connected: ' + frame);

            // For each subscription the user has, subscribe to the appropriate topic
            document.querySelectorAll('[data-job-posting-id][data-user-id]').forEach(element => {
                const jobPostingId = element.dataset.jobId;
                const userId = element.dataset.userId;
                const topic = `/topic/job/${jobPostingId}/type/${userId}`;

                stompClient.subscribe(topic, function (msg) {
                    showNotification(msg.body);
                });
            });
        });
    }
});

function showNotification(message) {
    alert(`🔔 ${message}`);
}
// Chat-gpt was used to help build this file

function showNotification(message) {
    alert(`🔔 ${message}`);
}

function subscribeAllTopics(stompClient) {
    document
        .querySelectorAll('[data-job-posting-id][data-role]')
        .forEach(el => {
            const jobId = el.dataset.jobPostingId;
            const role  = el.dataset.role;
            const topic = `/topic/job/${jobId}/${role}`;
            console.log('Subscribing to', topic);
            stompClient.subscribe(topic, msg => {
                console.log('▶️ got message on', topic, msg.body);
                showNotification(msg.body);
            });
        });
}

document.addEventListener('DOMContentLoaded', function() {
    if (!document.querySelectorAll('[data-job-posting-id][data-role]').length) return;
    const prefix = document.head.getAttribute("data-context-path") || "";
    const socket = new SockJS(`${window.location.origin}`+prefix+`/ws`);
    const stompClient = Stomp.over(socket);

    stompClient.connect(
        {},
        frame => {
            console.log('STOMP connected:', frame);
            subscribeAllTopics(stompClient);
        },
        err => console.error('STOMP error:', err)
    );
    subscribeAllTopics(stompClient);
});
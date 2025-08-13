// Chat-gpt was used to help build this file
const subscribed = new Set();
let hasConnected = false;

function showNotification(message) {
    alert(`🔔 ${message}`);
}

function subscribeAllTopics(stompClient) {
    document
        .querySelectorAll('[data-job-posting-id][data-role]')
        .forEach(el => {
            const jobId = el.dataset.jobPostingId;
            const role = el.dataset.role;
            const topic = `/topic/job/${jobId}/${role}`;
            if (subscribed.has(topic)) {
                return;
            }
            subscribed.add(topic);

            console.log('Subscribing to', topic);
            stompClient.subscribe(topic, msg => {
                console.log('▶️ got message on', topic, msg.body);
                showNotification(msg.body);
            });
        });
}

document.addEventListener('DOMContentLoaded', function () {
    if (hasConnected) {
        return;
    }
    hasConnected = true;
    if (!document.querySelectorAll('[data-job-posting-id][data-role]').length) return;
    const prefix = document.head.getAttribute("data-context-path") || "";
    const sockUrl = `${prefix}/ws`;

    console.log('Opening Web Socket...');
    const socket = new SockJS(sockUrl);
    const stompClient = Stomp.over(socket);

    stompClient.connect(
        {},
        frame => {
            console.log('STOMP connected:', frame);
            subscribeAllTopics(stompClient);
        },
        err => console.error('STOMP error:', err)
    );
});
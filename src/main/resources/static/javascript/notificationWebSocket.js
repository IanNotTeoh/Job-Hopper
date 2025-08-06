console.log('justLoggedIn =', document.body.dataset.justLoggedIn);

document.addEventListener('DOMContentLoaded', function() {
    let shouldConnect = document.body.dataset.justLoggedIn;
    const subs = document.querySelectorAll('[data-job-posting-id][data-role]');
    if (!subs.length) return;
    // if (shouldConnect === 'true') {
    const prefix = document.head.getAttribute("data-context-path") || "";

    const socket = new SockJS(`${window.location.origin}`+prefix+`/ws`);
    const stompClient = Stomp.over(socket);

    stompClient.connect(
        {},
        frame => {
            console.log('✅ STOMP connected:', frame);
            subscribeAllTopics(stompClient);
        },
        err => console.error('❌ STOMP error:', err)
    );
    const jobPostingId = document.querySelector('data-job-posting-id')
    const jobPostingRole = document.querySelector('data-role')
    console.log(jobPostingRole, jobPostingId)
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

});

function showNotification(message) {
    alert(`🔔 ${message}`);
}

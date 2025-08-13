// Chat-gpt was used to help build this file
const subscribed = new Set();
let hasConnected = false;

function getBadgeCount() {
    const el = document.getElementById('notifications_number_small');
    const n = parseInt((el?.textContent || '').trim(), 10);
    return Number.isFinite(n) ? Math.max(0, n) : 0; // this line was done
    // with chat-gpt as it keeps your badge count valid, non-negative, and
    // resilient to bad/empty text
}

function setBadgeCount(n) {
    const display = n > 99 ? '99+' : String(n);
    const show = n > 0;
    // Update both mobile + desktop badges if you have two
    document.querySelectorAll('#notifications_number_small, #notifications_number_desktop, .notification-badge')
        .forEach(el => {
            el.textContent = show ? display : '';
            el.classList.toggle('d-none', !show);
            el.setAttribute('aria-label', show ? `${n} unread notifications` : 'No unread notifications');
            el.setAttribute('aria-hidden', show ? 'false' : 'true');
        });
}

function incrementBadge() {
    setBadgeCount(getBadgeCount() + 1);
}

function showNotification(message) {
    incrementBadge();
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
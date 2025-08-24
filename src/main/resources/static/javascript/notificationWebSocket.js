// Chat-gpt was used to help build this file
const subscribed = new Set();
let hasConnected = false;

async function prependNewNotificationToToday() {
    const userEl = document.getElementById('js-context');
    const userId = userEl.dataset.userId;
    const prefix = document.head.getAttribute("data-context-path") || "";
    const panel = document.querySelector('#notif-today .panel-scroll');
    if (!panel) return;

    // fetch the new notification
    const latestResp = await fetch(`${prefix}/notifications/latest-id/${userId}`);
    const notificationId = parseInt(await latestResp.text(), 10);
    if (!Number.isFinite(notificationId) || notificationId < 0) {
        return;
    }

    // fetch the server-rendered fragment HTML
    const resp = await fetch(`${prefix}/notifications/component/${notificationId}`, {
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    });
    if (!resp.ok) {
        console.warn('Failed to fetch notification component:', resp.status);
        return;
    }
    const fragmentHtml = (await resp.text()).trim();
    console.log('Fetched fragment:', fragmentHtml);
    if (!fragmentHtml) return;

    // remove "No notifications today" if present
    panel.querySelector('[data-empty-notif]')?.remove();

    const row = document.createElement('div');
    row.className = 'row mx-0';
    const inner = document.createElement('div');
    inner.innerHTML = fragmentHtml;
    const card = inner.firstElementChild;
    if (!card) return;

    row.appendChild(card);
    panel.prepend(row);
    card.classList.add('notification-slide');
    toggleTodayOn();
}

function getBadgeCount() {
    const el = document.getElementById('notifications_number_small');
    const n = parseInt((el?.textContent || '').trim(), 10);
    return Number.isFinite(n) ? Math.max(0, n) : 0;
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

// Only updates unread count on receiving new notifications, not when removing subscriptions events
function incrementBadge() {
    setBadgeCount(getBadgeCount() + 1);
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
                // since msg is STOMP format, need to parse JSON body (WebSocketType record object)
                const payload = JSON.parse(msg.body);
                console.log('▶️ got message on', topic, payload.message);
                console.log(payload.userId)
                let idUsser = getCurrentUserId();
                if (payload.eventType === "NOTIFICATION_ADDED" && payload.userId === idUsser) {
                    incrementBadge();
                    prependNewNotificationToToday();
                }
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

function toggleTodayOn() {
    const isMobile = window.matchMedia('(max-width: 1399.98px)').matches;
    const notifPanels = document.querySelectorAll('.notif-collapse');
    const notifToggles = document.querySelectorAll('[data-collapse-group="notif"][data-bs-toggle="collapse"]');
    if (!isMobile) return;
    notifPanels.forEach((el, idx) => {
        const inst = bootstrap.Collapse.getOrCreateInstance(el, { toggle: false });
        if (idx === 0) {
            inst.show();
        } else {
            inst.hide();
        }
    });
    notifToggles.forEach((btn, idx) => setArrow(btn, idx === 0));
}

function getCurrentUserId() {
    const idUser = document.getElementById('js-context');
    const id = idUser.getAttribute("data-user-id");
    console.log("data-user-id =", id);

    return parseInt(id, 10)

}
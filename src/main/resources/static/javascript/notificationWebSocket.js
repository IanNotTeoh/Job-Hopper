// Chat-gpt was used to help build this file
let notificationStompClient = null;
let hasConnected = false;
const notifPrefix = document.head.getAttribute("data-context-path") || "";
const notifSockUrl = `${notifPrefix}/ws`;

async function prependNewNotificationToToday(notificationId) {
    const userEl = document.getElementById('js-context');
    const userId = userEl.dataset.userId;
    const prefix = document.head.getAttribute("data-context-path") || "";
    const panel = document.querySelector('#notif-today .panel-scroll');
    if (!panel) return;

    // fetch the server-rendered fragment HTML
    const resp = await fetch(`${prefix}/notifications/component/${notificationId}`, {
        headers: {'X-Requested-With': 'XMLHttpRequest'}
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

function subscribeToJobNotifications() {
    const currentUserId = document.getElementById('currentUserId')?.dataset.userId;
    const topic = `/topic/notif/${currentUserId}`;
    notificationStompClient.subscribe(topic, (incomingFrame) => {
        const payload = JSON.parse(incomingFrame.body);
        if (payload.recipientId == currentUserId) {
            prependNewNotificationToToday(payload.notificationId);
            incrementBadge();
        }
    })
}

function onSuccessfulJobNotifConnection() {
    hasConnected = true;
    subscribeToJobNotifications();
}

function connectToNotifWebsocket() {
    if (hasConnected) {
        console.log('Already connected to Web Socket For Notification');
        return;
    }
    console.log('Opening Web Socket For Notification...');
    const socket = new SockJS(notifSockUrl);
    notificationStompClient = Stomp.over(socket);
    notificationStompClient.connect(
        {},
        onSuccessfulJobNotifConnection,
        err => console.error("Failed to connect to notification web socket: " + err)
    );
}

function toggleTodayOn() {
    const isMobile = window.matchMedia('(max-width: 1399.98px)').matches;
    const notifPanels = document.querySelectorAll('.notif-collapse');
    const notifToggles = document.querySelectorAll('[data-collapse-group="notif"][data-bs-toggle="collapse"]');
    if (!isMobile) return;
    notifPanels.forEach((el, idx) => {
        const inst = bootstrap.Collapse.getOrCreateInstance(el, {toggle: false});
        if (idx === 0) {
            inst.show();
        } else {
            inst.hide();
        }
    });
    notifToggles.forEach((btn, idx) => setArrow(btn, idx === 0));
}

document.addEventListener('DOMContentLoaded', function () {
    if (hasConnected) {
        return;
    }
    connectToNotifWebsocket()
});
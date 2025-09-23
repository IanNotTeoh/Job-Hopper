const token = document.querySelector('meta[name="_csrf"]').content;
const header = document.querySelector('meta[name="_csrf_header"]').content;
const themeCssLink = document.getElementById('theme-css');
const prefix = document.head.getAttribute('data-context-path') || "";

// this tab persistence function is made with the aid of ChatGPT
function setTabParam(tabKey) {
    const url = new URL(window.location.href);
    url.searchParams.set('tab', tabKey);
    history.replaceState(null, '', url.toString());
}

function activateTabFromQuery() {
    const url = new URL(window.location.href);
    const tab = url.searchParams.get('tab');
    if (!tab) return;
    const tabMap = {
        'profile': '#v-pills-home',
        'about': '#v-pills-profile',
        'jobs': '#v-pills-messages',
        'reviews': '#v-pills-settings',
        'themes': '#v-pills-themes'
    };
    const target = tabMap[tab];
    if (!target) return;
    const trigger = document.querySelector(`[data-bs-toggle="pill"][href="${target}"]`);
    if (trigger) {
        // Bootstrap 5 tab activation
        const tabObj = new bootstrap.Tab(trigger);
        tabObj.show();
    }
}

async function submitThemeChange(userId, themeId) {
    try {
        const url = prefix + "/theme";
        const res = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [header]: token
            },
            body: JSON.stringify({
                userId: userId,
                themeId: themeId
            })
        });
        if (res.ok) {
            setTabParam('themes');
            location.reload();
        }
    } catch (e) {
        console.log(e);
    }
}

document.querySelectorAll('[data-bs-toggle="pill"]').forEach(tabElement => {
    tabElement.addEventListener('shown.bs.tab', (event) => {
        const id = event.target.getAttribute('href');
        const tabKey =
            id === '#v-pills-home' ? 'profile' :
                id === '#v-pills-profile' ? 'about' :
                    id === '#v-pills-messages' ? 'jobs' :
                        id === '#v-pills-settings' ? 'reviews' :
                            id === '#v-pills-themes' ? 'themes' : null;
        if (tabKey) setTabParam(tabKey);
    });
});

document.querySelectorAll('.equip-theme-btn').forEach(equipThemeButton => {
    console.log("firing");
    equipThemeButton.addEventListener('click', async event => {
        console.log("clicking");
        equipThemeButton.disable = true;
        const themeId = event.currentTarget.dataset.themeId;
        const userId = event.currentTarget.dataset.userId;
        await submitThemeChange(userId, themeId);
        equipThemeButton.disable = false;
    })
})

document.addEventListener("DOMContentLoaded", function () {
    activateTabFromQuery();
})


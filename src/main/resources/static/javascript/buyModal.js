
document.addEventListener("DOMContentLoaded", function () {
    const buyModal = document.getElementById('buyModal');
    const imgElement = document.getElementById('modalThemeImage');
    if (!buyModal) return;
    buyModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const itemName = trigger.getAttribute('data-name');
        const buyForm = document.getElementById('buyForm');
        if (itemName==="theme") {
           themeBuy(buyModal,buyForm,trigger,userId, imgElement)
        } else if (itemName === "ticket") {
            ticketBuy(buyModal,buyForm,trigger,userId)
            imgElement.removeAttribute('src');
            imgElement.classList.add('d-none');

        }
    });
})
function themeBuy(buyModal, buyForm, trigger, userId, imageElement ){
    const themeId = trigger.getAttribute('data-theme-id');
    const themeName = trigger.getAttribute('data-theme-name') || '';
    const themeCost = trigger.getAttribute('data-theme-cost') || '';
    const raw = trigger.getAttribute('data-image-url') || '';
    setElementAndCost(buyModal,themeName,themeCost)
    const prefix = document.head.getAttribute('data-context-path') || "";
    let imgSrc = raw;
    if (prefix && imgSrc.startsWith('/')) {
        imgSrc = prefix + imgSrc;
    }
    if (imageElement) {
        imageElement.src = imgSrc;  // e.g. "/images/Default.png"
        imageElement.alt = `${themeName} preview`;
        imageElement.classList.remove('d-none');
    }
    if (buyForm && themeId && userId) {
        const actionUrl = `${prefix}/buy/theme/${themeId}/${userId}`;
        buyForm.setAttribute('action', actionUrl);
    }
}
function ticketBuy(buyModal, buyForm , trigger , userId) {
    const ticketName = trigger.getAttribute("data-ticket-name");
    const ticketCost = trigger.getAttribute("data-ticket-cost");
    setElementAndCost(buyModal,ticketName,ticketCost)
    if (buyForm && userId) {
        const prefix = document.head.getAttribute('data-context-path') || "";
        const actionUrl = `${prefix}/buy/ticket/${userId}`;
        buyForm.setAttribute('action', actionUrl);
    }
}
function setElementAndCost(buyModal,name,cost) {
    buyModal.querySelector('.product-name').textContent = name;
    buyModal.querySelector('.product-cost').textContent = cost;
}
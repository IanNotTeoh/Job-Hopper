
document.addEventListener("DOMContentLoaded", function () {
    const buyModal = document.getElementById('buyModal');
    if (!buyModal) return;
    buyModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const itemName = trigger.getAttribute('data-name');
        const buyForm = document.getElementById('buyForm');
        if (itemName==="theme") {
           themeBuy(buyModal,buyForm,trigger,userId)
        } else if (itemName === "ticket") {
            ticketBuy(buyModal,buyForm,trigger,userId)
        }
    });
})
function themeBuy(buyModal, buyForm, trigger, userId ){
    const themeId = trigger.getAttribute('data-theme-id');
    const themeName = trigger.getAttribute('data-theme-name') || '';
    const themeCost = trigger.getAttribute('data-theme-cost') || '';
    setElementAndCost(buyModal,themeName,themeCost)
    if (buyForm && themeId && userId) {
        const prefix = document.head.getAttribute('data-context-path') || "";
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
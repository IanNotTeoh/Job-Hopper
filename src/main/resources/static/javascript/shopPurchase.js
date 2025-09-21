// Handling shop purchase confirmation modal

document.addEventListener("DOMContentLoaded", function () {
    const confirmPurchaseModal = document.getElementById('confirmPurchaseModal');

    confirmPurchaseModal.addEventListener('show.bs.modal', function (event) {
        const trigger = event.relatedTarget;
        const userId = trigger.getAttribute('data-userid');
        const confirmPurchaseForm = document.getElementById('confirmPurchaseForm');
        const prefix = document.head.getAttribute('data-context-path') || "";

        const purchaseId = trigger.getAttribute('data-purchaseid');
        const purchaseType = trigger.getAttribute('data-purchasetype');
        const purchasePrice = trigger.getAttribute('data-purchaseprice');

        document.getElementById('modalPurchaseType').textContent = purchaseType.toLowerCase();
        document.getElementById('modalPurchasePrice').textContent = purchasePrice;

        // post to different URLs depending on theme or ticket purchase
        if (purchaseType === 'theme') {
            const actionUrl = `${prefix}/buy/theme/${purchaseId}/${userId}`;
            confirmPurchaseForm.setAttribute('action', actionUrl);
        }
    });
});
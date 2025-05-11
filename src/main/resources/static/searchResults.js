function handlePageJump() {
    const input = document.getElementById('pageInput');
    // Chatgpt with use of raw value checking for e.g '8h' on input
    const rawValue = input.value.trim();
    const page = parseInt(input.value.trim());
    const maxPage = parseInt(input.getAttribute('max'));
    const userId = input.dataset.userId;
    const searchString = input.dataset.searchString || '';

    if (!/^\d+$/.test(rawValue)|| isNaN(page) || page <= 0 || page > maxPage) {
        const errorText = "The page number is outside the range (1 to " + (maxPage+1) + ").";
        document.getElementById("modalBodyText").innerText = errorText;
        document.getElementById("confirmJumpBtn").style.display = "none";
    } else {
        window.location.href = `/renovation/search/${userId}?pageNo=${(page-1)}&searchString=${encodeURIComponent(searchString)}`;

    }
    const confirmModal = new bootstrap.Modal(document.getElementById('confirmPageModal'));
    confirmModal.show();
}

document.addEventListener("DOMContentLoaded", function () {
    const input = document.getElementById('pageInput');
    const button = document.getElementById('goButton');

    input.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            handlePageJump();
        }
    });

    button.addEventListener('click', function () {
        handlePageJump();
    });
});


<!-- created with the help of AI -->
document.addEventListener('DOMContentLoaded', function () {
    const checkbox = document.getElementById('recordPublicCheckbox');
    const label = document.getElementById('switchLabel');

    const updateLabel = () => {
        if (checkbox.checked) {
            label.textContent = 'Public';
            label.style.color = '#001A59';
        } else {
            label.textContent = 'Private';
            label.style.color = '#FD3735';
        }
};

    checkbox.addEventListener('change', updateLabel);
    updateLabel();
});
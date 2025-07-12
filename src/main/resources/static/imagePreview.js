// JS Initially provided by ChatGPT (Mainly parts concerning DataTransfer and deleting logic), then further modified manually
document.addEventListener('DOMContentLoaded', function () {
    const imageInput = document.getElementById('jobImageUpload');
    const previewWrapper = document.getElementById('imagePreviewContainer');
    const clientErrorBox = document.getElementById('clientSideFileUploadError');
    const clientErrorMessage = document.getElementById('clientSideFileUploadErrorMessage');

    let selectedImages = [];

    function createFileListWithSelectedImages() {
        const fileList = new DataTransfer();
        selectedImages.forEach(image => fileList.items.add(image));
        imageInput.files = fileList.files;
    }

    imageInput.addEventListener('change', function () {
        const newlySelected = Array.from(imageInput.files);
        const totalSelected = selectedImages.length + newlySelected.length;
        console.log(totalSelected);
        if (totalSelected > 3) {
            clientErrorBox.classList.remove('d-none');
            clientErrorMessage.textContent = 'You can upload a maximum of 3 images.';
            imageInput.value = '';
        } else {
            clientErrorBox.classList.add('d-none');
            clientErrorMessage.textContent = '';
            selectedImages = [...selectedImages, ...newlySelected].slice(0, 3);
        }

        refreshPreview();

        // Create a new FileList with selected images
        createFileListWithSelectedImages();
    });

    function refreshPreview() {
        previewWrapper.innerHTML = '';

        selectedImages.forEach((imageFile, index) => {
            const reader = new FileReader();

            reader.onload = function (event) {
                const previewBox = document.createElement('div');
                previewBox.className = 'image-preview-box';
                previewBox.innerHTML = `
                    <img src="${event.target.result}" class="img-fluid object-fit-fill" alt="Selected Image">
                    <button type="button" class="btn-close position-absolute top-0 end-0 me-1 mt-1" aria-label="Remove image"></button>
                `;

                previewBox.querySelector('.btn-close').addEventListener('click', () => {
                    selectedImages.splice(index, 1);
                    refreshPreview();

                    createFileListWithSelectedImages()
                });

                previewWrapper.appendChild(previewBox);
            };

            reader.readAsDataURL(imageFile);
        });
    }
});
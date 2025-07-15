// JS Initially provided by ChatGPT (Mainly parts concerning DataTransfer and deleting logic), then further modified manually
document.addEventListener('DOMContentLoaded', function () {
    const imageInput = document.getElementById('jobImageUpload');
    const previewWrapper = document.getElementById('imagePreviewContainer');
    const clientErrorBox = document.getElementById('clientSideFileUploadError');
    const clientErrorMessage = document.getElementById('clientSideFileUploadErrorMessage');
    const jobImagesAttr = previewWrapper.getAttribute('data-job-images');

    let selectedImages = [];
    let existingImages = [];

    if(jobImagesAttr || jobImagesAttr!==null ){
        console.log(jobImagesAttr)

        const path =jobImagesAttr.slice(1,jobImagesAttr.length-1).split(",")
        existingImages = [path];
        displayExistingImages();
    }

    function createFileListWithSelectedImages() {
        const fileList = new DataTransfer();
        selectedImages.forEach(image => fileList.items.add(image));
        imageInput.files = fileList.files;
    }

    function validateNewlyAddedImages(totalSelected, errorMessages, newlySelected, validExtensions, maxFileSize) {
        if (totalSelected > 3) {
            errorMessages.add('You can upload a maximum of 3 images.');
        }

        newlySelected.forEach(image => {
            if (!validExtensions.includes(image.type)) {
                errorMessages.add('Image must be of type png, jpg or svg');
            }
            if (image.size > maxFileSize) {
                errorMessages.add('Image must be less than 5MB');
            }
        })
    }

    function hideClientImageError() {
        clientErrorBox.classList.add('d-none');
        clientErrorMessage.textContent = '';
    }

    function showClientImageError(messages) {
        clientErrorBox.classList.remove('d-none');
        clientErrorMessage.innerHTML = messages.map(msg => `<div>${msg}</div>`).join('');
    }

    imageInput.addEventListener('change', function () {
        const maxFileSize = 5 * 1024 * 1024;
        const validExtensions = ['image/png', 'image/jpeg', 'image/jpg', 'image/svg+xml'];
        const errorMessages = new Set();

        const newlySelected = Array.from(imageInput.files);
        const totalSelected = selectedImages.length + newlySelected.length;
        validateNewlyAddedImages(totalSelected, errorMessages, newlySelected, validExtensions, maxFileSize);

        if (errorMessages.size > 0) {
            showClientImageError(Array.from(errorMessages));
            imageInput.value = '';
            return;
        }
        hideClientImageError();
        selectedImages = [...selectedImages, ...newlySelected].slice(0, 3);

        refreshPreview();

        createFileListWithSelectedImages();
    });

    function displayExistingImages() {

        existingImages.forEach((imagePath, index) => {
            console.log(imagePath)
            const imageFilePath = imagePath.replace("\\", "/"); // normalise to /, e.g on linux rather than on \ windows
            const img = "/jobImage/" + imageFilePath.substring(filePath.lastIndexOf("/") + 1);
            const existingPreview = document.createElement('div');
            existingPreview.className = 'image-existing-preview';
            existingPreview.innerHTML = `
                    <img src="${img}" class="img-fluid object-fit-fill" alt="Selected Image">
                    <button type="button" class="btn-close position-absolute top-0 end-0 me-1 mt-1" aria-label="Remove image"></button>`;

            // ✅ Append it to the preview container
            previewWrapper.appendChild(existingPreview);
        });

    }

    function refreshPreview() {
        previewWrapper.innerHTML = '';

        selectedImages.forEach((imageFile, index) => {
            console.log(imageFile)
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
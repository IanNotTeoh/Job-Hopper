// JS Initially provided by ChatGPT (Mainly parts concerning DataTransfer and deleting logic), then further modified manually
document.addEventListener('DOMContentLoaded', function () {
    const imageInput = document.getElementById('jobImageUpload');
    const previewWrapper = document.getElementById('imagePreviewContainer');
    const clientErrorBox = document.getElementById('clientSideFileUploadError');
    const clientErrorMessage = document.getElementById('clientSideFileUploadErrorMessage');
    const jobImagesAttr = previewWrapper.getAttribute('data-job-images');
    const form = document.getElementById("jobForm");
    let selectedImages = [];
    let existingImages = [];
    // images that are send from the controller will be of type "existing"
    // adn new images added by teh user will be of type "new"


// this gets the images from job if any are passed in from the controller
    if (jobImagesAttr) {
        try {
            existingImages = JSON.parse(jobImagesAttr);
            selectedImages= existingImages.map(imagePath => {
                return {
                    type: "existing",
                    image: imagePath
                };
            });
            console.log(selectedImages);
            refreshPreview();
        } catch (e) {
            console.error("Failed to parse jobImagesAttr:", jobImagesAttr);
        }
    }

    form.addEventListener("submit", (e) => {
        const allImagesData = selectedImages.filter(img => img.type === "existing").map(img => img.image);

        const allImagesInput = document.getElementById("allImagesInput");
        allImagesInput.value = JSON.stringify(allImagesData);
    });


    function createFileListWithSelectedImages() {
        const fileList = new DataTransfer();
        selectedImages
            .filter(img => img.type === 'new')
            .forEach(image => fileList.items.add(image.image));
        imageInput.files = fileList.files;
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

        const inputFiles = Array.from(imageInput.files);

        const validNewEntries = [];
        const validFilesForInput = [];
        inputFiles.forEach(file => {
            const isValidType = validExtensions.includes(file.type);
            const isValidSize = file.size <= maxFileSize;

            if (!isValidType) {
                errorMessages.add(`Image must be of type png, jpg or svg`);
            }
            if (!isValidSize) {
                errorMessages.add(`Image must be of type png, jpg or svg`);
            }

            if (isValidType && isValidSize) {
                validNewEntries.push({ type: "new", image: file });
                validFilesForInput.push(file);
            }
        });
        const totalSelected = selectedImages.length + validNewEntries.length;
        if (totalSelected > 3) {
            validNewEntries.slice(3-totalSelected,totalSelected-3);
            validExtensions.slice(3-totalSelected,totalSelected-3);
            errorMessages.add('You can upload a maximum of 3 images.');
        }

        if (errorMessages.size > 0) {
            showClientImageError(Array.from(errorMessages));
        } else {
            hideClientImageError();
        }
        if (validNewEntries.length > 0) {
            selectedImages = [...selectedImages, ...validNewEntries].slice(0, 3);
            refreshPreview();
        }
        const dt = new DataTransfer();
        validFilesForInput.forEach(file => dt.items.add(file));
        imageInput.files = dt.files;
        createFileListWithSelectedImages();
    });

    function refreshPreview() {
        previewWrapper.innerHTML = '';

        selectedImages.forEach((imgEntry, index) => {
            const previewBox = document.createElement('div');
            previewBox.className = 'image-preview-box';

            if (imgEntry.type === 'existing') {
                previewBox.innerHTML = `
                <img th:src="${imgEntry.image}" class="img-fluid object-fit-fill" alt="Existing Image">
                <button type="button" class="btn-close position-absolute top-0 end-0 me-1 mt-1" aria-label="Remove image"></button>
            `;
                previewBox.querySelector('.btn-close').addEventListener('click', () => {
                    selectedImages = selectedImages.filter((img, idx) => idx !== index);
                    refreshPreview();
                    createFileListWithSelectedImages();
                });
                previewWrapper.appendChild(previewBox);
            } else if (imgEntry.type === 'new') {
                const reader = new FileReader();
                reader.onload = function (event) {
                    previewBox.innerHTML = `
                    <img src="${event.target.result}" class="img-fluid object-fit-fill" alt="Selected Image">
                    <button type="button" class="btn-close position-absolute top-0 end-0 me-1 mt-1" aria-label="Remove image"></button>
                `;
                    previewBox.querySelector('.btn-close').addEventListener('click', () => {
                        selectedImages.splice(index, 1);
                        refreshPreview();
                        createFileListWithSelectedImages();
                        console.log(selectedImages)
                    });
                    previewWrapper.appendChild(previewBox);
                };
                reader.readAsDataURL(imgEntry.image);
            }
        });
    }
});

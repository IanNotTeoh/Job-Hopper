function closeDropDownList(inputContainerElement) {
    console.log("closing dropdown list");
    var autocompleteTagsElement = inputContainerElement.querySelector(".autocomplete-items");
    if (autocompleteTagsElement) {
        inputContainerElement.removeChild(autocompleteTagsElement);
    }
}

function tagAutoComplete(containerElement, callback) {
    const tagInputField = document.getElementById("tagInput");
    console.log("tagInputField:", tagInputField);

    const inputContainerElement = containerElement;

    const MIN_TAG_LENGTH = 1
    const DEBOUNCE_DELAY = 300;

    let currentTimeout;
    let currentPromiseReject;

    const urlPrefix = document.head.getAttribute('data-context-path') || "";

    tagInputField.addEventListener("input", function () {
        const currentEnteredTagString = this.value;
        const userId = tagInputField.dataset.userId;
        const jobId = tagInputField.dataset.jobId;

        if (currentTimeout) {
            clearTimeout(currentTimeout);
        }

        if (currentPromiseReject) {
            currentPromiseReject({
                canceled: true
            });
        }

        if (!currentEnteredTagString || currentEnteredTagString.length < MIN_TAG_LENGTH) {
            closeTagDropDownList()
            return false;
        }

        let suggestedTags;
        currentTimeout = setTimeout(() => {
            closeTagDropDownList();
            currentTimeout = null;
            const url = `${urlPrefix}/job/${userId}/${jobId}/tags?q=${encodeURIComponent(currentEnteredTagString)}`;

            /* Create a new promise and send geocoding request */
            const promise = new Promise((resolve, reject) => {
                currentPromiseReject = reject;
                fetch(url)
                    .then(response => {
                        currentPromiseReject = null;
                        // check if the call was successful
                        if (response.ok) {
                            response.json().then(data => resolve(data));
                        } else {
                            response.json().then(data => reject(data));
                        }
                    });
            });

            promise.then((data) => {
                suggestedTags = data;
                const autocompleteTagElement = document.createElement("div");
                autocompleteTagElement.setAttribute("class", "autocomplete-items position-absolute start-0 end-0 bg-white border border-top-0 overflow-auto shadow");
                autocompleteTagElement.setAttribute("role", "listbox");
                autocompleteTagElement.setAttribute("id", "tag-autocomplete-listbox");
                inputContainerElement.appendChild(autocompleteTagElement);
                if (data.length === 0) {
                    const itemElement = document.createElement("div");
                    itemElement.innerHTML = "No matching tags";
                    itemElement.style.background = 'var(--SECONDARY)'
                    itemElement.style.pointerEvents = 'none';
                    itemElement.style.cursor = 'default';
                    autocompleteTagElement.appendChild(itemElement);
                } else {
                    /* For each tag in the results */
                    data.forEach(tagResult => {
                        /* Create a DIV element for each address: */
                        const itemElement = document.createElement("div");
                        /* Set formatted address as item value */
                        itemElement.innerHTML = tagResult;
                        itemElement.setAttribute("role", "option");
                        itemElement.setAttribute("tabindex", "0");
                        itemElement.addEventListener("click", function (e) {
                            /* Populate input fields with selected choice */
                            tagInputField.value = tagResult;
                            tagInputField.setAttribute("aria-controls", "tag-autocomplete-listbox");
                            tagInputField.setAttribute("aria-expanded", "true");
                            submitTagForm()
                            /* Close the list of autocompleted values: */
                            callback(tagResult);
                            closeTagDropDownList();
                        });
                        /* allowing for selection via tab key */
                        itemElement.addEventListener("keydown", (e) => {
                            if (e.key === "Enter") {
                                e.preventDefault();
                                tagInputField.value = tagResult;
                                submitTagForm();
                                callback(tagResult);
                                closeTagDropDownList();
                                tagInputField.focus();
                            }
                        });
                        autocompleteTagElement.appendChild(itemElement);
                    });
                }
            }, (err) => {
                if (!err.canceled) {
                    console.log(err);
                }
            });
        }, DEBOUNCE_DELAY)
    })

    function closeTagDropDownList() {
        closeDropDownList(inputContainerElement);
        tagInputField.setAttribute("aria-expanded", "false");
    }

    document.addEventListener("click", function (e) {
        if (e.target !== tagInputField) {
            closeTagDropDownList();
        } else if (!containerElement.querySelector(".autocomplete-items")) {
            // open dropdown list again
            var event = document.createEvent('Event');
            event.initEvent('input', true, true);
            tagInputField.dispatchEvent(event);
        }
    });
}

let canSubmitTag = true;

function submitTagForm(event) {
    if (event && typeof event.preventDefault === 'function') {
        event.preventDefault();
    }
    if (!canSubmitTag) return;

    const btn = document.getElementById("addInput");
    btn.disabled = true;
    btn.classList.add("disabled");

    const urlPrefix = document.head.getAttribute('data-context-path') || "";

    const input = document.getElementById("tagInput");
    const name = input.value.trim();
    const userId = input.getAttribute("data-user-id");
    const jobId = input.getAttribute("data-job-id");
    const url = `${urlPrefix}/job/add-tag/${userId}/${jobId}`;
    console.log("submitting tag url" + url);
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');
    const inputElement = document.getElementById("tag-autocomplete-container");
    closeDropDownList(inputElement);

    fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded",
            [csrfHeader]: csrfToken
        },
        body: `name=${encodeURIComponent(name)}`
    })
        .then(res => res.json().then(data => ({ok: res.ok, data})))
        .then(({ok, data}) => {
            const messageArea = document.getElementById("tagMessageArea");
            messageArea.innerHTML = "";

            if (ok) {
                input.value = "";

                const tagList = document.getElementById("tagList");
                if (tagList) {
                    const tag = data.tag;
                    const tagBadge = document.createElement("span");
                    tagBadge.className = "badge me-2 d-inline-flex align-items-center mt-1 mb-1";
                    tagBadge.style.fontSize = "medium";
                    tagBadge.style.backgroundColor = "var(--CANCEL_BUTTON)";
                    tagBadge.style.color = "var(--SECONDARY)";
                    tagBadge.style.wordBreak = "break-word";
                    tagBadge.style.overflowWrap = "break-word";
                    tagBadge.style.whiteSpace = "normal";
                    tagBadge.textContent = tag.name;
                    tagBadge.style.fontWeight = "500"
                    tagBadge.style.setProperty('--bs-badge-padding-y', '0.53em');

                    const closeBtn = document.createElement("button");
                    closeBtn.type = "button";
                    closeBtn.innerHTML = "&times;";
                    closeBtn.style.marginLeft = "0.5rem";
                    closeBtn.style.border = "none";
                    closeBtn.style.background = "transparent";
                    closeBtn.style.color = "white";
                    closeBtn.style.fontSize = "1rem";
                    closeBtn.style.cursor = "pointer";
                    closeBtn.setAttribute("data-tag-id", tag.id);
                    closeBtn.onclick = () => removeTag(closeBtn);

                    tagBadge.appendChild(closeBtn);
                    tagList.appendChild(tagBadge);
                }
            } else {
                for (const key in data) {
                    const message = data[key];
                    messageArea.innerHTML += `<div class="alert alert-danger w-100 ">${message}</div>`;
                }
            }
            canSubmitTag = false;
            btn.disabled = true;
            btn.classList.add("disabled");

            setTimeout(() => {
                canSubmitTag = true;
                btn.disabled = false;
                btn.classList.remove("disabled");
            }, 1000);
        })
        .catch(err => {
            console.error(err);
            document.getElementById("tagMessageArea").innerHTML =
                `<div class="alert alert-danger w-100">An unexpected error occurred.</div>`;
        });
}

function removeTag(button) {
    const urlPrefix = document.head.getAttribute('data-context-path') || "";
    const tagId = button.getAttribute("data-tag-id");
    const jobId = document.getElementById("tagInput").getAttribute("data-job-id");
    const userId = document.getElementById("tagInput").getAttribute("data-user-id");

    const url = `${urlPrefix}/job/delete-tag/${userId}/${jobId}`;
    console.log("deleting tag url" + url);
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded",
            [csrfHeader]: csrfToken
        },
        body: `tagId=${encodeURIComponent(tagId)}`
    })
        .then(res => res.json().then(data => {
            if (res.ok) {
                button.parentElement.remove();
            } else {
                alert((data.error || '') + " Fail to delete Tag.");

            }
        })).catch(error => {
        alert("An error occurred while trying to delete the tag. Please" +
            " try Later");
    })
}

console.log("tagAutoComplete initialized");
document.addEventListener("DOMContentLoaded", function () {
    tagAutoComplete(document.getElementById("tag-autocomplete-container"), (data) => {
        console.log("Selected tag:", data);
    });
});
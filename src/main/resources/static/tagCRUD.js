// this code was written with the help of chatgpt
const urlPrefix = document.head.getAttribute('data-context-path') || "";
document.addEventListener('DOMContentLoaded', () => {
    const tagInput = document.getElementById('tagInput');
    let currentTimeout;
    let currentPromiseReject;

    $("#tagInput").autocomplete({
        source: function (request, response) {
            if (currentTimeout) {
                clearTimeout(currentTimeout);
            }

            currentTimeout = setTimeout(() => {
                if (currentPromiseReject) {
                    currentPromiseReject({canceled: true});
                }

                const urlTemplate = urlPrefix + tagInput.getAttribute("data-filter");
                const url = urlTemplate.replace("#QUERY#", encodeURIComponent(request.term));
                console.log("fetching tag autocomplete url" + url);
                const fetchPromise = new Promise((resolve, reject) => {
                    currentPromiseReject = reject;
                    fetch(url)
                        .then(res => {
                            currentPromiseReject = null;
                            if (res.ok) {
                                return res.json().then(resolve);
                            } else {
                                return res.json().then(reject);
                            }
                        })
                        .catch(err => {
                            currentPromiseReject = null;
                            console.error("Fetch error:", err);
                            reject(err);
                        });
                });

                fetchPromise
                    .then(data => {
                        if (data.length === 0) {
                            response([{
                                label: "No matching tags", value: "",
                                display: true
                            }]);
                        } else {
                            response(data.slice(0, 5));
                        }
                    }).catch(err => {
                    if (!err.canceled) {
                        response([]);
                    }
                });
            }, 100);

        },
        minLength: 1,
        delay: 0, open: function () {
            $(".ui-menu-item-wrapper").each(function () {
                if ($(this).text() === "No matching tags") {
                    $(this).addClass("ui-autocomplete-nomatch");
                }
            });
        },
        select: function (event, ui) {
            if (!ui.item.value || ui.item.label === "No matching tags") {
                event.preventDefault();
                return;
            }
            const selectedValue = ui.item.value;
            const input = document.getElementById('tagInput');
            const form = document.getElementById('submitTag');
            if (!form) return;

            input.value = selectedValue;
            // Trigger AJAX submission instead of full form post
            submitTagForm({
                preventDefault: () => {
                }
            });
        }
    });
});

function submitTagForm(event) {
    event.preventDefault();

    const input = document.getElementById("tagInput");
    const name = input.value.trim();
    const userId = input.getAttribute("data-user-id");
    const recordId = input.getAttribute("data-record-id");
    const url = `${urlPrefix}/renovation/${userId}/tag/${recordId}`;
    console.log("submitting tag url" + url);
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');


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
                    tagBadge.style.backgroundColor = "#001A59";
                    tagBadge.style.color = "white";
                    tagBadge.style.wordBreak = "break-word";
                    tagBadge.style.overflowWrap = "break-word";
                    tagBadge.style.whiteSpace = "normal";
                    tagBadge.textContent = tag.name;
                    tagBadge.style.setProperty('--bs-badge-padding-y', '0.53em');
                    tagBadge.style.setProperty('--bs-badge-padding-x', '0.6em');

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
        })
        .catch(err => {
            console.error(err);
            document.getElementById("tagMessageArea").innerHTML =
                `<div class="alert alert-danger w-100">An unexpected error occurred.</div>`;
        });

    const messageArea = document.getElementById("tagMessageArea");

    // setTimeout(() => {
    //     messageArea.innerHTML = "";
    // }, 0.1 * 60 * 1000);
}

function removeTag(button) {
    const tagId = button.getAttribute("data-tag-id");
    const recordId = document.getElementById("tagInput").getAttribute("data-record-id");

    const url = `${urlPrefix}/renovation/tag/delete/${recordId}`;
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


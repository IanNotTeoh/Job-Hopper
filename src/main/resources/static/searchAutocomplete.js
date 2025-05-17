// this code was written with the help of chatgpt
    document.addEventListener('DOMContentLoaded', () => {
    const tagInput = document.getElementById('tagInput');
    let currentTimeout;
    let currentPromiseReject;

    $("#tagInput").autocomplete({
    source: function(request, response) {
    if (currentTimeout) {
    clearTimeout(currentTimeout);
}

    currentTimeout = setTimeout(() => {
    if (currentPromiseReject) {
    currentPromiseReject({ canceled: true });
}

    const urlTemplate = tagInput.getAttribute("data-filter");
    const url = urlTemplate.replace("#QUERY#", encodeURIComponent(request.term));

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
    response([{ label: "No matching tags", value: "",
    display:true }]);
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
    delay: 0,open: function () {
    $(".ui-menu-item-wrapper").each(function () {
    if ($(this).text() === "No matching tags") {
    $(this).addClass("ui-autocomplete-nomatch");
}
});
},
        select: function(event, ui) {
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
            submitTagForm({ preventDefault: () => {} });
        }
});
    });

function submitTagForm(event) {
    event.preventDefault();

    const input = document.getElementById("tagInput");
    const name = input.value.trim();
    const userId = input.getAttribute("data-user-id");
    const recordId = input.getAttribute("data-record-id");
    const url = `/renovation/${userId}/tag/${recordId}`;
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');


    fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" ,
            [csrfHeader]: csrfToken},
        body: `name=${encodeURIComponent(name)}`
    })
        .then(res => res.json().then(data => ({ ok: res.ok, data })))
        .then(({ ok, data }) => {
            const messageArea = document.getElementById("tagMessageArea");
            messageArea.innerHTML = "";

            if (ok) {
                messageArea.innerHTML = `<div class="alert alert-success w-50">${data.message}</div>`;
                input.value = "";

                const tagList = document.getElementById("tagList");
                if (tagList) {
                    const tagBadge = document.createElement("span");
                    tagBadge.className = "badge bg-primary me-2";
                    tagBadge.textContent = name;
                    tagList.appendChild(tagBadge);
                }
            } else {
                for (const key in data) {
                    const message = data[key];
                    messageArea.innerHTML += `<div class="alert alert-danger w-50 ">${message}</div>`;
                }
            }
        })
        .catch(err => {
            console.error(err);
            document.getElementById("tagMessageArea").innerHTML =
                `<div class="alert alert-danger w-50">An unexpected error occurred.</div>`;
        });

    const messageArea = document.getElementById("tagMessageArea");

    setTimeout(() => {
        messageArea.innerHTML = "";
    }, 0.1 * 60 * 1000);
}


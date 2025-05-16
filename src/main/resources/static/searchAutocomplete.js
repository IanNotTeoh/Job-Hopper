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
    const form = document.getElementById('submitTag');
    if (!form) return;
    document.getElementById('tagInput').value = selectedValue;
    form.submit();
}
});
});
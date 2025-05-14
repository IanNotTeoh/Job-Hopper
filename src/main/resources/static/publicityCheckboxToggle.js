function flipPublicity () {
    checkbox = document.getElementById("recordPublicCheckbox");
    checkbox.addEventListener("click", function () {
        isPublic = checkbox.checked;
        const url = `/renovation/${renovationId}/view/${recordId}/publicity`;

        fetch(url,
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
          },
        body: JSON.stringify({ public: isPublic }))
    })
}
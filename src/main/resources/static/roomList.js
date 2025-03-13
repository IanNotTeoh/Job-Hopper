    document.getElementById("add_room").addEventListener("click", function(event) {
    // Get the room name from the input field
    const roomInput = document.getElementById("name_room");
    const roomName = roomInput.value.trim();
    const errorDiv = document.getElementById("roomNameError");

    errorDiv.textContent = "";
    const regex = /^[a-zA-Z0-9 .,'-]+$/;
    const li = document.createElement("li");
    const roomList = document.getElementById("roomList");

        let name_list = document.querySelectorAll("#roomList li");

        try {
            if (roomName === "" || !regex.test(roomName)) {
                throw new Error("Room name must only include letters, numbers, spaces, dots, hyphens or apostrophes");
            }

            for (let element of name_list) {
                if (element.firstChild.nodeValue.trim() === roomName) {
                    throw new Error(`Room "${roomName}" already exists.`);
                }
            }

        } catch (e){
            errorDiv.textContent = e.message;
            return;
        }
        li.textContent = roomName;
        li.name = "Room";
        // Optionally, add a button to remove the room dynamically
        const removeButton = document.createElement("button");
        removeButton.textContent = "X";
        removeButton.classList.add("btn", "btn-primary");
        removeButton.addEventListener("click", function(){
        li.remove();
});
        li.appendChild(removeButton);
        roomList.appendChild(li);

});

document.getElementById("add_room").addEventListener("click", function() {
    // Get the room name from the input field
    const roomInput = document.getElementById("name_room");
    const roomName = roomInput.value.trim();
    const errorDiv = document.getElementById("roomNameError");
    errorDiv.textContent = "";

    const regex = /^[a-zA-Z0-9 .,'-]+$/;
    const roomList = document.getElementById("roomList");
    let name_list = document.querySelectorAll("#roomList li");

    // Room Validation
    function validateRoomName(roomName) {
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
    }

    // Adds room to front end as well as a hidden field for backend to access
    function addRoom(roomName) {
        // Creating list element for each room name
        const li = document.createElement("li");
        li.textContent = roomName;

        // Used to parse to the li which then can be parsed to the java controller
        const hiddenInput = document.createElement("input");
        hiddenInput.type = "hidden";
        hiddenInput.name = "rooms";
        hiddenInput.value = roomName;

        // Creating delete button
        const removeButton = document.createElement("button");
        removeButton.textContent = "X";
        removeButton.classList.add("btn", "btn-primary");
        removeButton.addEventListener("click", function(){
            li.remove();
            hiddenInput.remove();
        });

        li.appendChild(removeButton);
        roomList.appendChild(li);
        roomList.appendChild(hiddenInput);
        roomInput.value = "";
    }

    validateRoomName(roomName);
    addRoom(roomName)

});

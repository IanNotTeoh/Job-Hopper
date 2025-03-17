document.getElementById("add_room").addEventListener("click", function() {
    // Get the room name from the input field
    const roomInput = document.getElementById("name_room");
    const roomName = roomInput.value.trim();
    const errorDiv = document.getElementById("roomNameError");
    errorDiv.textContent = "";
    const roomList = document.getElementById("roomList");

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
    addRoom(roomName)
    toggleAddButton();
});

// Disable "Add Room" button if the input is empty
const addRoomButton = document.getElementById("add_room");
const roomInput = document.getElementById("name_room");

function toggleAddButton() {
    addRoomButton.disabled = roomInput.value.trim() === "";
}
// Check input initially and on each keystroke
roomInput.addEventListener("input", toggleAddButton);
// Ensure it's properly set on page load
toggleAddButton();
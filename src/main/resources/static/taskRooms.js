let rooms = [];
let selectedTaskRoomIds = [];
let error = [];

// Event listeners to run on pages, generated with help of Chatgpt
document.addEventListener("DOMContentLoaded", function () {
    let roomElements = document.querySelectorAll("li[id^='room-']");
    let selectedRoomIdsElement = document.querySelectorAll("li[id^='taskRoomsId-']");
    roomElements.forEach(roomElement => {
        const roomId = roomElement.id.split("room-")[1];
        const roomName = roomElement.textContent.trim();
        rooms.push({id: parseInt(roomId), name: roomName});
    });
    selectedRoomIdsElement.forEach(selectedRoomId => {
        selectedTaskRoomIds.push(parseInt(selectedRoomId.id.split("taskRoomsId-")[1], 10));
    });
    console.log("On LOAD!: " + selectedTaskRoomIds)
    updateTaskRoomList();

    // Add hidden attributes on submit form
    const form = document.getElementById("taskForm");
    if (form) {
        form.addEventListener("submit", function () {
            selectedTaskRoomIds.forEach(id => {
                const input = document.createElement("input");
                input.type = "hidden";
                input.name = "taskRooms";
                input.value = id;
                form.appendChild(input);
            });
        });
    }
});

function updateTaskRoomList() {
    const roomList = document.getElementById("list-container");
    roomList.innerHTML = "";
    rooms.forEach((room) => {
        const badge = document.createElement("span");
        const isSelected = selectedTaskRoomIds.includes(room.id);

        badge.id = `room-${room.id}`;
        badge.classList.add(
            "btn",
            "btn-sm",
            isSelected ? "btn-primary" : "btn-outline-primary",
            "mx-2", "mb-2"
        );

        badge.style.cursor = "pointer";
        badge.style.border = "2px solid #5699e3";
        badge.textContent = room.name + (isSelected ? " ×" : " +");

        badge.setAttribute("role", "button"); // autofocusing
        badge.setAttribute("tabindex", "0");

        // Handles toggling of colours and room list if room selected
        if (isSelected) {
            const hidden = document.createElement("input");
            hidden.type = "hidden";
            hidden.name = "taskRooms";
            hidden.value = room.id;
            badge.style.backgroundColor = "#5699e3";
            badge.style.color = "white";
            badge.appendChild(hidden);
        } else {
            badge.style.backgroundColor = "white";
            badge.style.color = "#5699e3";
            badge.style.border = "2px solid #5699e3";
        }

        // Makes whole badge clickable
        badge.addEventListener("click", () => {
            if (isSelected) {
                selectedTaskRoomIds =
                    selectedTaskRoomIds.filter(id => id !== room.id);
            } else {
                selectedTaskRoomIds.push(room.id);
            }
            updateTaskRoomList();
        });

        roomList.appendChild(badge);
        console.log(selectedTaskRoomIds)
    });
}
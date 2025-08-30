let rooms = [];
let selectedJobRoomIds = [];
let error = [];

// Event listeners to run on pages, generated with help of Chatgpt
document.addEventListener("DOMContentLoaded", function () {
    let roomElements = document.querySelectorAll("li[id^='room-']");
    let selectedRoomIdsElement = document.querySelectorAll("li[id^='jobRoomsId-']");
    roomElements.forEach(roomElement => {
        const roomId = roomElement.id.split("room-")[1];
        const roomName = roomElement.textContent.trim();
        rooms.push({id: parseInt(roomId), name: roomName});
    });
    selectedRoomIdsElement.forEach(selectedRoomId => {
        selectedJobRoomIds.push(parseInt(selectedRoomId.id.split("jobRoomsId-")[1], 10));
    });
    console.log("On LOAD!: " + selectedJobRoomIds)
    updateJobRoomList();

    // Add hidden attributes on submit form
    const form = document.getElementById("jobForm");
    if (form) {
        form.addEventListener("submit", function () {
            selectedJobRoomIds.forEach(id => {
                const input = document.createElement("input");
                input.type = "hidden";
                input.name = "jobRooms";
                input.value = id;
                form.appendChild(input);
            });
        });
    }
});

function updateJobRoomList() {
    const roomList = document.getElementById("list-container");
    roomList.innerHTML = "";
    rooms.forEach((room) => {
        const badge = document.createElement("span");
        const isSelected = selectedJobRoomIds.includes(room.id);

        badge.id = `room-${room.id}`;
        badge.classList.add(
            "btn",
            "btn-sm",
            isSelected ? "custom-room-badge-selection-outline" : "custom-room-badge-selection-outline-grey",
            "mx-2", "mb-2", "text-break"
        );

        badge.textContent = room.name + (isSelected ? " ×" : " +");

        badge.setAttribute("role", "button"); // autofocusing
        badge.setAttribute("tabindex", "0");

        // Handles toggling of colours and room list if room selected
        if (isSelected) {
            const hidden = document.createElement("input");
            hidden.type = "hidden";
            hidden.name = "jobRooms";
            hidden.value = room.id;
            badge.style.backgroundColor = "var(--SECONDARY-BUTTON)";
            badge.style.color = "var(--SECONDARY_BUTTON)";
            badge.appendChild(hidden);
        } else {
            badge.style.backgroundColor = "transparent";
            badge.style.color = "var(--CANCEL_BUTTON)";
            badge.style.border = "2px solid var(--CANCEL_BUTTON)";
        }

        // Makes whole badge clickable
        badge.addEventListener("click", () => {
            if (isSelected) {
                selectedJobRoomIds =
                    selectedJobRoomIds.filter(id => id !== room.id);
            } else {
                selectedJobRoomIds.push(room.id);
            }
            updateJobRoomList();
        });

        roomList.appendChild(badge);
    });
}
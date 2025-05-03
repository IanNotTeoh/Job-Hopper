let rooms = [];
let error = []

// Function to add a new room
function addRoom() {
    const inputField = document.getElementById("name_room");
    const errorField = document.getElementById("roomNameError");
    const errorDiv = document.getElementById("room_error");

    let roomName = inputField.value.trim();
    const regexPattern = /^[\p{L}0-9 .,'-]+$/u;
    if (!regexPattern.test(roomName)) {
        errorDiv.style.display = "block";
        errorField.innerHTML = "Renovation record room names must only" +
            " include letters, numbers, spaces, dots, hyphens or" +
            " apostrophes";
        return false;
    }

    errorDiv.style.display = "none";
    errorField.innerHTML = "";
    inputField.value = "";

    rooms.push(roomName);
    updateRoomList();
}

function addRoomList(roomName) {
    rooms.push(roomName);
    updateRoomList();
}

function updateRoomList() {
    const roomListTitle = document.getElementById("roomTitle");
    const roomList = document.getElementById("list-container");
    roomList.innerHTML = "";
    if (rooms.length === 0) {
        roomListTitle.style.display = "none";
    } else {
        roomListTitle.style.display = "block";
    }
    rooms.forEach((room, index) => {
        const li = document.createElement("li");
        li.classList.add("d-flex", "justify-content-between", "align-items-center", "p-2", "border", "rounded", "mb-2", "text-break");
        li.id = `room-${index}`; // Corrected template string

        li.innerHTML = `
            <span>${room}</span>
            <input type="hidden" name="rooms" value="${room}">
            <button type="button" class="btn btn-sm elimination " onclick="removeRoom(${index})">X</button>
        `;

        roomList.appendChild(li);
    });

    // Select all buttons and apply styles
    document.querySelectorAll(".elimination").forEach(button => {
        button.style.background = "#6699CC";
        button.style.color = "#ffffff";
        button.style.border = "none";
        button.style.transition = "background-color 0.4s ease, transform 0.3s ease";
        button.style.width = "40px";
        button.style.padding = "5px 10px";  // Adjust padding for a smaller
        // button
        button.style.fontSize = "0.7rem";
        button.style.margin = "0 0 0 1rem"

        button.addEventListener("mouseover", function () {
            this.style.backgroundColor = "#001A59";
            this.style.transform = "scale(1.05)";
        });

        button.addEventListener("mouseout", function () {
            this.style.backgroundColor = "#6699CC";
            this.style.transform = "scale(1)";
        });
    });

}

// Function to remove a room
function removeRoom(index) {
    rooms.splice(index, 1);
    updateRoomList();
}

document.addEventListener("DOMContentLoaded", function () {
    let roomElements = document.querySelectorAll("li[id^='room-']");
    roomElements.forEach(function (roomElement) {
        addRoomList(roomElement.textContent);
    });
    formatDatePicker();
    descriptionCount();
});

function formatDatePicker() {
    flatpickr("#taskDate", {
        dateFormat: "d/m/Y",
        weekNumbers: false,
        allowInput: true
    });
}

function descriptionCount() {
    const counter = document.getElementById("counter");
    const description = document.getElementById("description");
    const maxValue = document.getElementById("maxValue");
    const numberOfWords=[...description.value.normalize("NFC")].length.toString();
    counter.textContent = [...description.value.normalize("NFC")].length.toString();
    if (numberOfWords>512) {
        counter.style.color="red";
        maxValue.style.color = "red";
    } else {
        counter.style.color="black";
        maxValue.style.color = "black";
    }
}

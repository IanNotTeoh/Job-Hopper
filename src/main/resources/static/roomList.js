let rooms = [];
let taskRoomIndices = [];
let error = [];

// Event listeners to run on pages
document.addEventListener("DOMContentLoaded", function () {
    let roomElements = document.querySelectorAll("li[id^='room-']");
    let indexElements = document.querySelectorAll("li[id^='roomIndex-']");
    const listContainer = document.getElementById("list-container");
    roomElements.forEach(roomElement => rooms.push(roomElement.textContent));
    indexElements.forEach(indexElement => {
        taskRoomIndices.push(parseInt(indexElement.textContent, 10));
    });

    // Initialize room/task list depending on context
    if (listContainer && listContainer.dataset.roomType === "task") {
        updateTaskRoomList();
    } else {
        updateRoomList();
    }

    // Setup form submit behavior (task room list only)
    const form = document.getElementById("taskForm");
    if (form) {
        form.addEventListener("submit", function () {
            taskRoomIndices.forEach(i => {
                const input = document.createElement("input");
                input.type = "hidden";
                input.name = "taskRooms";
                input.value = rooms[i];
                form.appendChild(input);

                const indexInput = document.createElement("input");
                indexInput.type = "hidden";
                indexInput.name = "taskRoomIndicesList";
                indexInput.value = i;
                form.appendChild(indexInput);
            });
        });
    }
    descriptionCount();
});

function updateTaskRoomList() {
    const roomList = document.getElementById("list-container");
    roomList.innerHTML = "";
    rooms.forEach((room, index) => {
        const li = document.createElement("li");
        const span = document.createElement("span");
        const button = document.createElement("button");
        const isSelected = taskRoomIndices.includes(index);

        li.className = "d-flex justify-content-between align-items-center p-2 border rounded mb-2 text-break";
        li.id = `room-${index}`;
        span.textContent = room;
        span.style.opacity = isSelected ? "1" : "0.3";
        button.type = "button";
        button.className = "btn btn-sm elimination";
        button.textContent = isSelected ? "x" : "Add";
        styleToggleButton(button, isSelected);
        button.onclick = () => {
            if (isSelected) {
                taskRoomIndices = taskRoomIndices.filter(i => i !== index);
            } else {
                taskRoomIndices.push(index);
            }
            updateTaskRoomList();
        };
        li.appendChild(span);
        li.appendChild(button);
        roomList.appendChild(li);
    });
}

function updateRoomList() {
    const roomList = document.getElementById("list-container");
    const title = document.getElementById("roomTitle");

    roomList.innerHTML = "";
    title.style.display = rooms.length ? "block" : "none";
    rooms.forEach((room, index) => {
        const li = document.createElement("li");
        li.className = "d-flex justify-content-between align-items-center p-2 border rounded mb-2 text-break";
        li.id = `room-${index}`;
        li.innerHTML = `
            <span>${room}</span>
            <input type="hidden" name="rooms" value="${room}">
            <button type="button" class="btn btn-sm elimination">x</button>
        `;
        roomList.appendChild(li);
        const button = li.querySelector("button");
        styleRedButton(button);
        button.onclick = () => removeRoom(index);
    });
}

function styleToggleButton(button, isSelected) {
    if (isSelected) {
        styleRedButton(button); // x = red
    } else {
        styleBlueButton(button); // Add = blue
    }
}

function styleRedButton(button) {
    styleButtonBase(button);
    button.style.background = "#FD3735";
    button.addEventListener("mouseout", () => button.style.backgroundColor = "#FD3735");
}

function styleBlueButton(button) {
    styleButtonBase(button);
    button.style.background = "#6699CC";
    button.addEventListener("mouseout", () => button.style.backgroundColor = "#6699CC");
}

function styleButtonBase(button) {
    button.style.color = "#ffffff";
    button.style.border = "none";
    button.style.width = "40px";
    button.style.padding = "5px 10px";
    button.style.fontSize = "0.7rem";
    button.style.marginLeft = "1rem";
    button.style.transition = "background-color 0.4s ease, transform 0.3s ease";
    button.addEventListener("mouseover", () => {
        button.style.backgroundColor = "#001A59";
        button.style.transform = "scale(1.05)";
    });
    button.addEventListener("mouseout", () => {
        button.style.transform = "scale(1)";
    });
}

// Add a new room from input field to rooms list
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

// Remove a room from rooms list
function removeRoom(index) {
    rooms.splice(index, 1);
    updateRoomList();
}

// Setup task date selector
document.addEventListener("DOMContentLoaded", () => {
    const displayInput = document.getElementById("taskDate");
    const btn          = document.getElementById("openDatePicker");
    const hook = document.createElement("input");
    hook.type = "hidden";
    document.body.appendChild(hook);

    const picker = flatpickr(hook, {
        appendTo:    document.body,
        clickOpens:  false,
        allowInput:  true,
        disableMobile: true,
        positionElement: btn,
        dateFormat:  "d/m/Y",
        onChange:    (d, str) => str && (displayInput.value = str)
    });
    btn.addEventListener("click", () => picker.open());
});

// Counting description characters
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
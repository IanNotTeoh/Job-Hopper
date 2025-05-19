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
        const li = document.createElement("li");
        const span = document.createElement("span");
        const button = document.createElement("button");
        const isSelected = selectedTaskRoomIds.includes(room.id);

        li.className = "d-flex justify-content-between align-items-center p-2 border rounded mb-2 text-break";
        li.id = `room-${room.id}`;
        span.textContent = room.name;
        span.style.opacity = isSelected ? "1" : "0.3";
        button.type = "button";
        button.className = "btn btn-sm elimination";
        button.textContent = isSelected ? "x" : "Add";
        styleToggleButton(button, isSelected);
        button.onclick = () => {
            if (isSelected) {
                selectedTaskRoomIds = selectedTaskRoomIds.filter(id => id !== room.id);
            } else {
                selectedTaskRoomIds.push(room.id);
            }
            updateTaskRoomList();
        };
        li.appendChild(span);
        li.appendChild(button);
        roomList.appendChild(li);
        console.log(selectedTaskRoomIds)
    });
}

function styleToggleButton(button, isSelected) {
    if (isSelected) {
        styleRedButton(button);
    } else {
        styleBlueButton(button);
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

// Setup task date selector
document.addEventListener("DOMContentLoaded", () => {
    const displayInput = document.getElementById("taskDate");
    const btn = document.getElementById("openDatePicker");
    const hook = document.createElement("input");
    hook.type = "hidden";
    document.body.appendChild(hook);

    const picker = flatpickr(hook, {
        appendTo: document.body,
        clickOpens: false,
        allowInput: true,
        disableMobile: true,
        positionElement: btn,
        dateFormat: "d/m/Y",
        onChange: (d, str) => str && (displayInput.value = str)
    });
    btn.addEventListener("click", () => picker.open());
});

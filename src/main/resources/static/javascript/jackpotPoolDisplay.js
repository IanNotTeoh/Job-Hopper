let hasConnectedToJackpot = false;

const jackpotPrefix = document.head.getAttribute("data-context-path") || "";
const jackpotSockUrl = `${jackpotPrefix}/ws`;
const jackpotPoolText = document.getElementById("jackpotPool");
let jackpotStompClient = null;

function updateDisplay(amountToDisplay) {
    // TODO: USE GSAP TO ANIMATE NICELY
    jackpotPoolText.textContent = amountToDisplay.toLocaleString();
}

function subscribeToJackpot() {
    jackpotStompClient.subscribe("/topic/jackpot", (incomingFrame) => {
        const jackpotPoolUpdate = JSON.parse(incomingFrame.body);
        let amountToDisplay = 0
        if (jackpotPoolUpdate && typeof jackpotPoolUpdate.amount === "number") {
            amountToDisplay = jackpotPoolUpdate.amount;
        }
        if (Number.isFinite(amountToDisplay)) {
            updateDisplay(amountToDisplay);
        }
    })
}

function onSuccessfulJackpotConnection() {
    hasConnectedToJackpot = true;
    subscribeToJackpot();
}

function connectToJackpotStomp() {
    if (hasConnectedToJackpot) {
        console.log('Already connected to Web Socket For Jackpot');
        return;
    }
    console.log('Opening Web Socket For Jackpot...');
    const socket = new SockJS(jackpotSockUrl);
    jackpotStompClient = Stomp.over(socket);
    jackpotStompClient.connect(
        {},
        onSuccessfulJackpotConnection,
        err => console.error('STOMP JACKPOT connection to websocket error:', err)
    );
}

document.addEventListener('DOMContentLoaded', function () {
    if (hasConnectedToJackpot) {
        return;
    }
    connectToJackpotStomp();
});
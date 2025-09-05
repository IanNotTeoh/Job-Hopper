gsap.registerPlugin(gsap.MotionPathPlugin);
let hasConnectedToJackpot = false;

const jackpotPrefix = document.head.getAttribute("data-context-path") || "";
const jackpotSockUrl = `${jackpotPrefix}/ws`;
const jackpotPoolText = document.getElementById("jackpotPool");
let jackpotStompClient = null;
let reconnectDelay = 500;

function updateJackpotDisplay(amountToDisplay) {
    console.log("updating jackpot display")
    const currentValue = parseFloat(jackpotPoolText.textContent.replace(/,/g, '')) || 0;
    const targetValue = Number(amountToDisplay) || 0;
    gsap.killTweensOf(jackpotPoolText);
    const obj = {val: currentValue};

    gsap.to(obj, {
        val: targetValue,
        duration: 1.5,
        ease: "power2.out",
        onUpdate: () => {
            jackpotPoolText.textContent = obj.val.toLocaleString(undefined, {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }
    });
}

function subscribeToJackpot() {
    jackpotStompClient.subscribe("/topic/jackpot", (incomingFrame) => {
        const jackpotPoolUpdate = JSON.parse(incomingFrame.body);
        let amountToDisplay = 0
        if (jackpotPoolUpdate && typeof jackpotPoolUpdate.jackpotPoolCount === "number") {
            amountToDisplay = jackpotPoolUpdate.jackpotPoolCount;
        }
        if (Number.isFinite(amountToDisplay)) {
            if (window.jackpotUILock?.isDisplayLocked) {
                console.log("JackpotUILock: " + amountToDisplay);
                window.jackpotUILock.queuePoolValue(amountToDisplay);
            } else {
                console.log("JackpotUILock: " + window.jackpotUILock?.isDisplayLocked);
                updateJackpotDisplay(amountToDisplay);
            }
        }
    })
}

function onSuccessfulJackpotConnection() {
    hasConnectedToJackpot = true;
    subscribeToJackpot();
}


/**
 * Waits a while before trying to connect again, increase reconnect delay
 * exponentially
 */
function onErrorJackpotConnection(err) {
    console.error('STOMP JACKPOT connection to websocket error:', err)
    setTimeout(connectToJackpotStomp, Math.min(reconnectDelay, 10000));
    reconnectDelay *= 2;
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
        err => onErrorJackpotConnection(err)
    );
}

function disconnectFromJackpotConnection() {
    if (!hasConnectedToJackpot) {
        console.log('Error trying to disconnect: Client is already disconnected from Jackpot');
        return;
    }
    try {
        jackpotStompClient.disconnect()
        console.log("Successfully disconnected from Jackpot")
    } catch (e) {
        console.error('Error trying to disconnect from Jackpot: ', e)
    }
}

document.addEventListener('DOMContentLoaded', function () {
    if (hasConnectedToJackpot) {
        return;
    }
    connectToJackpotStomp();
});

window.addEventListener("beforeunload", disconnectFromJackpotConnection)
// this needs to be exported so that jackpotPoolDisplayLock can use it
window.__updateJackpotDisplay = (amountToDisplay) => updateJackpotDisplay(amountToDisplay);

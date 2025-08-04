document.addEventListener('DOMContentLoaded', function() {
    // Get the justLoggedIn value from a data attribute that we'll add to the body
    let shouldConnect = document.body.dataset.justLoggedIn;

    console.log("Just logged in: " + shouldConnect);
    if (shouldConnect === 'true') {

        const socket = new SockJS('ws');
        const stompClient = Stomp.over(socket);

        stompClient.connect({}, function (frame) {
            console.log('Connected: ' + frame);

            stompClient.subscribe('/topic/notifications', function (msg) {
                alert("🔔 Notification: " + msg.body);
            });

            if (stompClient.connected) {
                stompClient.send("/app/notify", {}, "Hello from frontend!");
            } else {
                console.error("WebSocket not connected yet!");
            }
        });
    }
});
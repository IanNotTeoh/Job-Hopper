const lobbyMusic = document.getElementById("lobby-music");

function playNew() {
    // Reset audio
    lobbyMusic.pause();
    lobbyMusic.currentTime = 0;
    lobbyMusic.play();
}

function playContinue(time) {
    lobbyMusic.pause();
    lobbyMusic.currentTime = time;
    lobbyMusic.play();
}

document.addEventListener("DOMContentLoaded", function () {
    lobbyMusic.volume = 0.4;
    lobbyMusic.loop = true;
    let musicTime = sessionStorage.getItem("music-timer");
    if (musicTime !== null) {
        playContinue(musicTime);
        sessionStorage.removeItem("music-timer");
    } else {
        playNew();
    }

});

document.addEventListener("click", function () {
    if (lobbyMusic.paused)
    lobbyMusic.play();
});

window.addEventListener("beforeunload", function () {
    lobbyMusic.pause();
    sessionStorage.setItem("music-timer", lobbyMusic.currentTime);
});
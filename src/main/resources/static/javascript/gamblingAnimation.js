gsap.registerPlugin(gsap.MotionPathPlugin)

let numCoins = 100
let coins = []
let screenWidth = window.innerWidth
let screenHeight = window.innerHeight


const overlayEl = document.getElementById("jackpotOverlay");

const jackpotAnimationContainer = document.getElementById("jackpotContainer");

window.addEventListener('resize', () => {
    screenWidth = window.innerWidth;
    screenHeight = window.innerHeight;
    clearCoins();
    spawnCoins();
});

function createCoin() {
    let coin = document.createElement("div")
    coin.setAttribute("class", "jackpot-coin")
    document.body.appendChild(coin)
    coins.push(coin);
    return coin
}

function clearCoins() {
    for (let coin of coins) {
        gsap.killTweensOf(coin);
        coin.remove();
    }
    coins = [];
}

function animateCoin(coin) {
    let scaleFactor = Power3.easeIn(Math.random())
    let duration = 1
    gsap.set(coin, {y: -300, x: gsap.utils.random(0, screenWidth - 20), scale: 1})
    gsap.to(coin, {
        y: screenHeight,
        duration: duration,
        ease: "none",
        delay: gsap.utils.random(0, 4),
        rotation: "random(60,120)",
        onComplete: animateCoin,
        onCompleteParams: [coin]
    })
}

function spawnCoins() {
    for (let i = 0; i < numCoins; i++) {
        let coin = createCoin();
        animateCoin(coin);
    }
}

document.addEventListener("DOMContentLoaded", function () {
    spawnCoins()
})

document.addEventListener("DOMContentLoaded", function () {

    const timeline = gsap.timeline({
        onStart: () => {
            overlayEl.style.display = "block";
            gsap.to(overlayEl, {opacity: 1, duration: 0.3, pointerEvents: 'auto'});
        },
        onComplete: () => {
            gsap.to(overlayEl, {opacity: 0, duration: 0.3, pointerEvents: 'none'});
            overlayEl.style.display = "none";
            clearCoins();
        }
    });
    timeline.fromTo(jackpotAnimationContainer,
        {scale: 0.1, opacity: 0},
        {
            scale: 10,
            opacity: 1,
            duration: 5,
            rotation: 720,
            ease: "elastic.out(1, 0.4)",
            transformOrigin: "center center"
        }
    ).to(jackpotAnimationContainer, {
        scale: 0.1,
        opacity: 0,
        duration: 2,
        rotation: 720,
        ease: "elastic.in(1, 0.4)",
        transformOrigin: "center center"
    });
});
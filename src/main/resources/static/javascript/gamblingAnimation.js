gsap.registerPlugin(gsap.MotionPathPlugin)

let numCoins = 50
let coins = []
let coinScreenWidth = window.innerWidth
let coinScreenHeight = window.innerHeight
let animationPlaying = false


const overlayEl = document.getElementById("jackpotOverlay");

const jackpotTextAnimationContainer = document.getElementById("jackpotText");
const coinsStage = document.getElementById('jackpotCoins');

window.addEventListener('resize', () => {
    if (animationPlaying) {
        updateStageSize()
        clearCoins();
        spawnCoins();
    }
});

function getStageSize() {
    const stageSize = coinsStage.getBoundingClientRect();
    return {width: stageSize.width, height: stageSize.height};
}

function updateStageSize() {
    const {width, height} = getStageSize();
    coinScreenWidth = width;
    coinScreenHeight = height;
}

function createCoin() {
    let coin = document.createElement("div")
    coin.setAttribute("class", "jackpot-coin")
    coinsStage.appendChild(coin)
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
    let duration = 1
    gsap.set(coin, {y: -400, x: gsap.utils.random(0, coinScreenWidth - 20), scale: 1})
    gsap.to(coin, {
        y: coinScreenHeight,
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

function playJackpotAnimation() {
    const rabbit = document.getElementById("jackpotRabbit");
    gsap.set(rabbit, {
        xPercent: -50,
        yPercent: -50,
        transformOrigin: "50% 50%",
        transformPerspective: 800,
        scale: 0.1,
        opacity: 0,
        willChange: "transform"
    });
    gsap.set(jackpotTextAnimationContainer, {
        xPercent: -50,
        yPercent: -50,
        transformOrigin: "50% 50%",
        willChange: "transform"
    })
    const timeline = gsap.timeline({
        onStart: () => {
            animationPlaying = true;
            overlayEl.style.display = "block";
            gsap.to(overlayEl, {opacity: 1, duration: 0.3, pointerEvents: 'auto'});
            updateStageSize()
            spawnCoins();
        },
        onComplete: () => {
            animationPlaying = false;
            gsap.to(overlayEl, {opacity: 0, duration: 0.3, pointerEvents: 'none'});
            overlayEl.style.display = "none";
            clearCoins();
            rabbit.style.display = "none";
        }
    });

    timeline.fromTo(jackpotTextAnimationContainer,
        {scale: 0.1, opacity: 0},
        {
            scale: 1,
            opacity: 1,
            y: '-20vh',
            duration: 5,
            rotation: 720,
            ease: "elastic.out(1, 0.4)",
            transformOrigin: "center center"
        }
    ).to(rabbit,
        {
            opacity: 1,
            scale: 1,
            rotationY: 1080,        // full 3D spin on Y axis
            rotationX: 360,         // tilt spin on X axis
            duration: 5,
            ease: "elastic.out(1, 0.4)",
        },
        "<"
    ).to(jackpotTextAnimationContainer, {
        scale: 0.1,
        opacity: 0,
        duration: 2,
        rotation: 720,
        y: '-20vh',
        ease: "elastic.in(1, 0.4)",
        transformOrigin: "center center"
    }).to(rabbit,
        {
            opacity: 0,
            scale: 0.1,
            duration: 2,
            rotationY: "+=360",  // extra spin as it leaves
            ease: "elastic.in(1, 0.4)"
        },
        "<");
}

document.getElementById("spinForm").addEventListener("submit", function (e) {
    e.preventDefault(); // stops form from refreshing page

    const wagerAmount = document.getElementById("wagerAmount").value.trim();
});

document.addEventListener("DOMContentLoaded", function () {
    playJackpotAnimation();
});
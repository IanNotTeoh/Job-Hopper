gsap.registerPlugin(gsap.MotionPathPlugin)

let numCoins = 50
let coins = []
let coinScreenWidth = window.innerWidth
let coinScreenHeight = window.innerHeight
let animationPlaying = false


const overlayEl = document.getElementById("jackpotOverlay");

const jackpotTextAnimationContainer = document.getElementById("jackpotText");
const coinsStage = document.getElementById('jackpotCoins');

/**
 * this here is to make sure the coins are responsive to a sudden change in screen size
 */
window.addEventListener('resize', () => {
    if (animationPlaying) {
        updateStageSize()
        clearCoins();
        spawnCoins();
    }
});

/**
 * this gets the size of the coinStage html which is basically a boundaries of where a coin can spawn
 * @returns {{width: number, height: number}}
 */
function getStageSize() {
    const stageSize = coinsStage.getBoundingClientRect();
    return {width: stageSize.width, height: stageSize.height};
}

/**
 * this updates the boundaries of where a coin can spawn by calling getStageSize()
 *
 * sets the coinScreenWidth and coinScreenHeight global variables
 */
function updateStageSize() {
    const {width, height} = getStageSize();
    coinScreenWidth = width;
    coinScreenHeight = height;
}

/**
 * Creates a `jackpot-coin` element and add it as a child to `coinStage html element` to be displayed
 *
 * It is then added to a list of coin elements called `coins` so that we can delete all the coins easily on page
 * refresh or animation ends
 *
 * Finally, returns the created coin element
 * @returns {HTMLDivElement} the created coin element
 */
function createCoin() {
    let coin = document.createElement("div")
    coin.setAttribute("class", "jackpot-coin")
    coinsStage.appendChild(coin)
    coins.push(coin);
    return coin
}

/**
 * For each coin in the list of coins on screen, kill their tween (animation) and then remove them from the html
 */
function clearCoins() {
    for (let coin of coins) {
        gsap.killTweensOf(coin);
        coin.remove();
    }
    coins = [];
}

/**
 * Takes in a coin element and animates it
 *
 * Makes it spawn at a random location within the coinStage boundaries and tells it to fall down to the bottom of the
 * coinStage
 *
 * It recursively calls itself once the coin reaches the bottom and passes the same coin back to be re-spawned at the top
 * of the coinStage
 * @param coin the coin element to animate
 */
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

/**
 * for each coin in the list of coins, animate them
 */
function spawnCoins() {
    for (let i = 0; i < numCoins; i++) {
        let coin = createCoin();
        animateCoin(coin);
    }
}

/**
 * This is the function responsible for the jackpot animation
 */
function playJackpotAnimation() {
    const rabbit = document.getElementById("jackpotRabbit");
    gsap.set(rabbit, {         // <-------- here is initiates the rabbit
        xPercent: -50,
        yPercent: -50,
        transformOrigin: "50% 50%",
        transformPerspective: 800,
        scale: 0.1,
        opacity: 0,
        willChange: "transform"
    });
    gsap.set(jackpotTextAnimationContainer, {
        xPercent: -50,         // <-------- here is initiates the jackpot text
        yPercent: -50,
        transformOrigin: "50% 50%",
        willChange: "transform"
    })
    const timeline = gsap.timeline({ // creates a gsap animation timeline
        onStart: () => { // this runs code at the start of the animation timeline
            animationPlaying = true;
            overlayEl.style.display = "block"; // makes the jackpot animation layer visible
            rabbit.style.display = "block"; //makes the rabbit visible

            gsap.to(overlayEl, {opacity: 1, duration: 0.3, pointerEvents: 'auto'}); // makes the jackpot overlay opaque
            updateStageSize() // sets the coinStage boundaries for the coin spawn locations
            spawnCoins(); //spawn coins

        },
        onComplete: () => { // code runs once the timeline as a whole stops playing
            animationPlaying = false;
            gsap.to(overlayEl, {opacity: 0, duration: 0.3, pointerEvents: 'none'});
            overlayEl.style.display = "none";
            clearCoins();
            rabbit.style.display = "none"; // removes all animation elements from the html
            window.jackpotUILock?.releasePoolDisplay() // Let the latest jackpot value, which is 0, show now
        }
    });

    timeline.fromTo(jackpotTextAnimationContainer, // this here animates the jackpot text and rabbit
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
        "<" // <----- the "<" means animate at the same time as the previous animation,
        // so the rabbit and jackpot text will start their animation at the same time
    ).to(jackpotTextAnimationContainer, {
        scale: 0.1,
        opacity: 0,
        duration: 2,
        rotation: 720,            // <---- once the previous two animations are finished playing (5s duration), play exit animation
        y: '-20vh',
        ease: "elastic.in(1, 0.4)",
        transformOrigin: "center center"
    }).to(rabbit,
        {
            opacity: 0,
            scale: 0.1,
            duration: 2,
            rotationY: "+=360",
            ease: "elastic.in(1, 0.4)"
        },
        "<");
}
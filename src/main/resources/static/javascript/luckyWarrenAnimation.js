gsap.registerPlugin(gsap.MotionPathPlugin)

const buttonContainer = document.getElementById("kenoGrid");
const overlayEl = document.getElementById("winOverlay");
const winTextAnimationContainer = document.getElementById("winText");
const cardsStage = document.getElementById('cards');

let cards = []
export function animation(selectedNumbers) {
    createCard(selectedNumbers)
    spawnCards(selectedNumbers)
    clearCards();



    gsap.set(winTextAnimationContainer, {
        xPercent: -50,         // <-------- here is initiates the jackpot text
        yPercent: -50,
        transformOrigin: "50% 50%",
        willChange: "transform"
    })

    const timeline = gsap.timeline({ // creates a gsap animation timeline
        onStart: () => { // this runs code at the start of the animation timeline
            overlayEl.style.display = "block"; // makes the jackpot animation layer visible
            spawnCards(selectedNumbers); //spawn coins
        },
        onComplete: () => { // code runs once the timeline as a whole stops playing
            overlayEl.style.display = "none";
            clearCards(selectedNumbers);
        }
    })
    timeline.fromTo(winTextAnimationContainer, // this here animates the jackpot text and rabbit
        {scale: 0.1, opacity: 0},
        {
            scale: 1,
            opacity: 1,
            y: '-20vh',
            duration: 100000000000,
            rotation: 720,
            ease: "elastic.out(1, 0.4)",
            transformOrigin: "center center"
        }
    );

}

function createCard(selectedNumbers) {
    let card = document.createElement("div")
    card.setAttribute("class", "gameCard")
    cardsStage.appendChild(card)
    cards.push(card);
    return card
}

/**
 * For each coin in the list of coins on screen, kill their tween (animation) and then remove them from the html
 */
function clearCards() {
    for (let card of cards) {
        gsap.killTweensOf(card);
        card.remove();
    }
    cards = [];
}



/**
 * for each coin in the list of coins, animate them
 */
function spawnCards(selectedNumbers) {
    for (let i = 0; i < selectedNumbers.length; i++) {
        let card = createCard();
        animateCard(card)
    }
}

function animateCard(card) {
    gsap.set(card,{x: 100,y: 100, scale: 1})
}



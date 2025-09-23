gsap.registerPlugin(gsap.MotionPathPlugin)

const overlayEl = document.getElementById("animationOverlay");
const cardsStage = document.getElementById('cards');

let cards = []

function createCards(selectedNumbers) {
    for (let i = 0; i < selectedNumbers.length; i++) {
        let card = document.createElement("div");
        card.className = "gameCard";

        let text = document.createElement("div");
        text.className = "cardText";
        text.textContent = selectedNumbers[i];
        card.appendChild(text);

        cardsStage.appendChild(card);
        cards.push(card);
    }
    return cards;
}

function clearCards() {
    for (let card of cards) {
        gsap.killTweensOf(card);
        card.remove();
    }
    cards = [];
}

export function animation(selectedNumbers) {
    createCards(selectedNumbers);

    const timeline = gsap.timeline({
        onStart: () => {
            overlayEl.style.display = "block"; // makes the animation layer visible
        },
        onComplete: () => {
            // overlayEl.style.display = "none";
            // clearCards(selectedNumbers);
        }
    })
    cards.forEach(card => {
        // 1. start offscreen at the bottom
        gsap.set(card, {
            xPercent: -50,
            yPercent: -50,
            y: window.innerHeight + 100,
            scale: 0.1,
            opacity: 0,
            rotation: 0,
            transformOrigin: "center center"
        });

        // 2. animate up into view
        timeline.to(card, {
            scale: 1,
            opacity: 1,
            y: window.innerHeight * 0.5,
            duration: 1,
            ease: "power2.out",
            rotation: 360
        })

            // 3. hold at top for 1 second
            .to(card, {duration: 1})

            // 4. fade/scale out or fly away
            .to(card, {
                opacity: 0,
                scale: 0.2,
                y: -100,
                duration: 0.5,
                ease: "power1.in",
            });
    });
}



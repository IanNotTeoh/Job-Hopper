gsap.registerPlugin(gsap.MotionPathPlugin)

const overlayEl = document.getElementById("animationOverlay");
const cardsStage = document.getElementById('cards');
const text = document.getElementById("resultText");
const matchSFX = document.getElementById("matchSFX");
const bonkSFX = document.getElementById("bonkSFX");
const winSFX = document.getElementById("major-win-sfx");
const minorWinSFX = document.getElementById("minor-win-sfx");
const loseSFX = document.getElementById("loseSFX");
let nonMatchedNumbers = [];
let cards = []

export function playSFX(type) {
    // Reset audio
    [bonkSFX, matchSFX, winSFX, loseSFX].forEach(sfx => {
        sfx.pause();
        sfx.currentTime = 0;
    });

    switch(type) {
        case "bonkSFX":
            bonkSFX.play()
            break;
        case "matchSFX":
            matchSFX.play()
            break;
        case "winSFX":
            winSFX.play()
            break;
        case "minorWinSFX":
            minorWinSFX.play()
            break;
        case "loseSFX":
            loseSFX.play()
            break;
    }
}

function createCards(drawnNumbers, matchedNumbers) {
    function createCardsFromList(inputList, classString) {
        for (let i = 0; i < inputList.length; i++) {
            let card = document.createElement("div");
            card.className = classString;

            let text = document.createElement("div");
            text.className = "card-text";
            text.textContent = inputList[i];
            card.appendChild(text);

            cardsStage.appendChild(card);
            cards.push(card);
        }
    }

    nonMatchedNumbers = drawnNumbers.filter(num => !matchedNumbers.includes(num));
    createCardsFromList(nonMatchedNumbers, "gameCard");
    createCardsFromList(matchedNumbers, "gameCard match");

    return cards;
}

function clearCards() {
    for (let card of cards) {
        gsap.killTweensOf(card);
        card.remove();
    }
    cards = [];
}

export function animation(drawnNumbers, matchedNumbers, message, onComplete) {
    createCards(drawnNumbers, matchedNumbers);

    const timeline = gsap.timeline({
        onStart: () => {
            overlayEl.style.display = "block"; // makes the animation layer visible
        },
        onComplete: () => {
            gsap.delayedCall(2, () => {  // Delay reset so user can see result
                overlayEl.style.display = "none";
                clearCards(drawnNumbers);

                const resultDisplay = document.getElementById("luckyWarrenStatusDisplay");
                resultDisplay.textContent = message;
                playSFX()
                resultDisplay.classList.remove("d-none");

                document.querySelectorAll(".btn-keno").forEach(btn => { // reset all buttons back to original
                    gsap.set(btn, {clearProps: "background"});
                    btn.setAttribute("aria-pressed", "false");
                    btn.disabled = false;
                });

                if (typeof onComplete === "function") { // enable bet button
                    onComplete();
                }
            });
        }
    })
    cards.forEach(card => {
        const number = parseInt(card.textContent);
        const btn = document.querySelector(`.btn-keno[data-number="${number}"]`);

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
            duration: 0.25,
            ease: "power2.out",
            rotation: 360
        })

            // 3. hold at top for .25 second
            .to(card, {
                duration: .5,
                onStart: () => {
                    // update the button color when this card appears
                    if (matchedNumbers.includes(number)) {
                        gsap.to(btn, {background: "linear-gradient(180deg, #11830b, #42783d)", duration: 0.2});
                        playSFX("matchSFX");
                    } else {
                        gsap.to(btn, {background: "linear-gradient(180deg, #8a0202, #833734)", duration: 0.2});
                        playSFX("bonkSFX");
                    }
                }
            })

            // 4. fade/scale out or fly away
            .to(card, {
                opacity: 0,
                scale: 0.2,
                y: -100,
                duration: 0.25,
                ease: "power1.in",
            })
    });
}



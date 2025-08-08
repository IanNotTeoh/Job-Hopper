function triggerJackpotAnimation() {
    const overlay = document.getElementById('jackpot-overlay');
    overlay.style.display = 'flex';

    gsap.fromTo(".jackpot-text",
        {scale: 0, opacity: 0},
        {
            scale: 3,
            opacity: 1,
            duration: 1,
            ease: "elastic.out(1, 0.5)",
            onComplete: () => {
                gsap.to(".jackpot-text", {
                    scale: 0,
                    opacity: 0,
                    delay: 1.5,
                    duration: 0.8,
                    onComplete: () => overlay.style.display = 'none'
                });
            }
        }
    );
}

// Demo: Trigger the animation after 1 second (you can remove this)
window.onload = () => setTimeout(triggerJackpotAnimation, 1000);
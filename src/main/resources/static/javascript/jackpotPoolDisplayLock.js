if (window.jackpotUILock == null) {
    /**
     * Sets the window property window.jackpotUILock to hold the following functions
     * get lockPoolDisplay()
     * holdPoolDisplay(12s)
     * releasePoolDisplay()
     * queuePoolValue(jackpotPoolDisplay)
     */
    window.jackpotUILock = (function () {
        let isLocked = false;
        let pendingJackpotValueToDisplay = null;
        let timer = null;

        function apply(jackpotPoolDisplay) {
            if (typeof window.__updateJackpotDisplay === 'function') {
                window.__updateJackpotDisplay(jackpotPoolDisplay);
            }
        }

        return {
            get isDisplayLocked() {
                return isLocked;
            },

            holdPoolDisplay(ms = 12000) {
                console.log("locking the display")
                isLocked = true;
                if (timer) clearTimeout(timer);
                timer = setTimeout(() => this.releasePoolDisplay(), ms);
            },

            releasePoolDisplay() {
                console.log("release pool display")
                isLocked = false;
                if (timer) {
                    clearTimeout(timer);
                    timer = null;
                }
                if (pendingJackpotValueToDisplay != null) {
                    const jackpotPoolDisplay = pendingJackpotValueToDisplay;
                    pendingJackpotValueToDisplay = null;
                    apply(jackpotPoolDisplay);
                }
            },

            queuePoolValue(jackpotPoolDisplay) {
                pendingJackpotValueToDisplay = jackpotPoolDisplay;
            }
        };
    })();
}

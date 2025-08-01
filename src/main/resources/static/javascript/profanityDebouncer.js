/**
 * Sets up a debounced profanity check on an <input> and calls back
 * with the JSON result when ready.
 *
 * @param {HTMLElement} containerElement  wrapper around your <input>
 * @param {(data: any) => void} callback  invoked with the parsed JSON
 */
function perspectiveDebouncer(containerElement, callback) {
    // find your input inside the container
    const inputContainerElement = document.createElement("div");
    inputContainerElement.className = "input-container";
    containerElement.appendChild(inputContainerElement);

    const inputField = document.getElementById("tagInput");
    inputContainerElement.appendChild(inputField);

    const MIN_LENGTH    = 1;      // only start checking after 1+ chars
    const DEBOUNCE_MS   = 1000;   // 1 query per second

    let currentTimeout;
    let currentPromiseReject;

    const prefix = document.head.getAttribute("data-context-path") || "";

    inputField.addEventListener("input", function () {
        const text = this.value.trim();

        // cancel any pending debounce
        if (currentTimeout) {
            clearTimeout(currentTimeout);
        }
        // cancel any in-flight promise
        if (currentPromiseReject) {
            currentPromiseReject({ canceled: true });
        }

        // if too short, bail
        if (!text || text.length < MIN_LENGTH) {
            return false;
        }

        // schedule a new check
        currentTimeout = setTimeout(() => {
            currentTimeout = null;

            // build your URL (adjust to match your controller)
            const url = `${prefix}/api/profanity/check?text=${encodeURIComponent(text)}`;

            // create a cancelable promise around fetch
            const promise = new Promise((resolve, reject) => {
                currentPromiseReject = reject;
                fetch(url)
                    .then(response => {
                        currentPromiseReject = null;
                        if (response.ok) {
                            return response.json().then(resolve);
                        } else {
                            return response.json().then(data => reject(data));
                        }
                    })
                    .catch(err => reject(err));
            });

            promise
                .then(data => {
                    // pass the JSON back to your callback
                    callback(data);
                })
                .catch(err => {
                    // ignore cancellations
                    if (err.canceled) return;
                    console.error("Profanity check error:", err);
                });

        }, DEBOUNCE_MS);
    });
}

// initialize after DOM load
document.addEventListener("DOMContentLoaded", () => {
    perspectiveDebouncer(
        document.getElementById("tag-autocomplete-container"),
        data => {
            // data.containsProfanity === true/false
            const msg = document.getElementById("tagMessageArea");
            msg.innerHTML = "";
            if (data.containsProfanity) {
                msg.textContent = "⚠️ Tag contains profanity.";
                msg.className = "text-danger";
            }
        }
    );
});

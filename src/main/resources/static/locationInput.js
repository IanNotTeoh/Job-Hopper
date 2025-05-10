document.addEventListener("DOMContentLoaded", () => {
    const apiKey = "GEOAPIFY_API_KEY"; // Replace with your actual key

    const streetInput = document.getElementById("streetInput");

    // Fetch user's country based on IP
    fetch("https://ip-api.com/json") // Use HTTPS instead of HTTP
        .then((response) => response.json())
        .then((data) => {
            const userCountry = data.countryCode; // Use countryCode (ISO alpha-2) for biasing

            // Initialize Geoapify autocomplete
            const autocomplete = new Geoapify.GeocoderAutocomplete(
                streetInput,
                apiKey,
                {
                    type: "street",
                    placeholder: "Enter street address...",
                    skipIcons: true,
                    bias: {
                        country: userCountry // Bias autocomplete to user's country
                    }
                }
            );

            // Handle selection event
            autocomplete.on("select", (value) => {
                if (!value || !value.properties) {
                    alert("Invalid address selection."); // As per AC13
                    return;
                }

                const props = value.properties;
                streetInput.value = `${props.street || ''} ${props.housenumber || ''}`.trim();
                document.getElementById("postcodeInput").value = props.postcode || '';
                document.getElementById("cityInput").value = props.city || props.town || props.village || '';
                document.getElementById("countryInput").value = props.country || '';
            });
        })
        .catch((error) => {
            console.error("IP Geolocation error:", error);
        });
});


// dropdown toggle provided by chatGPT
document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.getElementById('locationToggle');
    const collapseTarget = document.getElementById('locationSection');
    let isCooldown = false;

    toggle.addEventListener('click', () => {
        if (isCooldown) return;
        isCooldown = true;
        setTimeout(() => {
            isCooldown = false;
        }, 400);
        toggle.classList.toggle('expanded');
    });

    collapseTarget.addEventListener('hidden.bs.collapse', () => {
        toggle.classList.remove('expanded');
    });
});
// you may think this file is ChatGPT due to the number of comments, but it was actually made following
// GeoApify's tutorial, the comments were left in so other team members can walk through the code easily.
function addressAutocomplete(containerElement, callback) {
    // create container for the input field and the address suggestions
    const inputContainerElement = document.createElement("div");
    inputContainerElement.setAttribute("class", "input-container");
    containerElement.appendChild(inputContainerElement);

    // create input element
    const addressInputField = document.getElementById("streetAddress");
    inputContainerElement.appendChild(addressInputField);

    const MIN_ADDRESS_LENGTH = 3;
    // this here is the delay before sending another API request
    const DEBOUNCE_DELAY = 300;

    let currentTimeout;
    let currentPromiseReject;

    const prefix = document.head.getAttribute('data-context-path') || "";

    /* Process a user input: */
    addressInputField.addEventListener("input", function (e) {
        const currentValue = this.value;

        // Cancel previous timeout
        if (currentTimeout) {
            clearTimeout(currentTimeout);
        }

        // Cancel previous request promise
        if (currentPromiseReject) {
            currentPromiseReject({
                canceled: true
            });
        }

        // Skip empty or short address strings
        if (!currentValue || currentValue.length < MIN_ADDRESS_LENGTH) {
            closeDropDownList();
            return false;
        }
        /* Current autocomplete items data */
        let suggestedAddresses;
        /* Call the Address Autocomplete API with a delay */
        currentTimeout = setTimeout(() => {
            currentTimeout = null;
            closeDropDownList();

            /* Create a new promise and send geocoding request */
            const promise = new Promise((resolve, reject) => {
                currentPromiseReject = reject;
                const url = `${prefix}/get-locations?searchString=${encodeURIComponent(currentValue)}`;
                fetch(url)
                    .then(response => {
                        currentPromiseReject = null;
                        // check if the call was successful
                        if (response.ok) {
                            response.json().then(data => resolve(data));
                        } else {
                            response.json().then(data => reject(data));
                        }
                    });
            });

            promise.then((data) => {
                suggestedAddresses = data.results;
                /*create a DIV element that will contain the address (values):*/
                const autocompleteItemsElement = document.createElement("div");
                autocompleteItemsElement.setAttribute("class", "autocomplete-items");
                autocompleteItemsElement.setAttribute("role", "listbox");
                autocompleteItemsElement.setAttribute("id", "address-autocomplete-listbox");
                autocompleteItemsElement.setAttribute("tabindex", "-1");
                addressInputField.setAttribute("aria-controls", "address-autocomplete-listbox");
                addressInputField.setAttribute("aria-expanded", "true");
                inputContainerElement.appendChild(autocompleteItemsElement);
                if (data.results.length === 0) {
                    const itemElement = document.createElement("div");
                    itemElement.innerHTML = "No location suggestions are available.";
                    autocompleteItemsElement.appendChild(itemElement);
                } else {
                    /* For each address in the results */
                    data.results.forEach((addressResult, index) => {
                        /* Create a DIV element for each address: */
                        const itemElement = document.createElement("div");
                        /* Set formatted address as item value */
                        itemElement.innerHTML = addressResult.formatted;
                        itemElement.setAttribute("role", "option");
                        itemElement.setAttribute("tabindex", "0");
                        const selectAddress = () => {
                            const suggestedAddress = suggestedAddresses[index];
                            addressInputField.value = suggestedAddress.address_line1;
                            autofillOtherAddressFields(suggestedAddress);
                            callback(suggestedAddress);
                            closeDropDownList();
                            addressInputField.focus();
                        };
                        itemElement.addEventListener("click", selectAddress);
                        itemElement.addEventListener("keydown", (e) => {
                            if (e.key === "Enter") {
                                e.preventDefault();
                                selectAddress();
                            }
                        });
                        autocompleteItemsElement.appendChild(itemElement);
                    });
                }
            }, (err) => {
                if (!err.canceled) {
                    console.log(err);
                }
            });
        }, DEBOUNCE_DELAY);
    });

    function closeDropDownList() {
        var autocompleteItemsElement = inputContainerElement.querySelector(".autocomplete-items");
        if (autocompleteItemsElement) {
            inputContainerElement.removeChild(autocompleteItemsElement);
        }
        addressInputField.setAttribute("aria-expanded", "false");
    }

    /*
    Fills up the other address input fields other than streetAddress
     */
    function autofillOtherAddressFields(address) {
        const suburbInputField = document.getElementById("suburb");
        const cityInputField = document.getElementById("city");
        const postcodeInputField = document.getElementById("postcode");
        const countryInputField = document.getElementById("country");
        if (address.country != null && countryInputField != null) {
            countryInputField.value = address.country;
        }
        if (address.postcode != null && postcodeInputField != null) {
            postcodeInputField.value = address.postcode;
        }
        if (address.city != null && cityInputField != null) {
            cityInputField.value = address.city;
        }
        if (address.suburb != null && suburbInputField != null) {
            suburbInputField.value = address.suburb;
        } else {
            suburbInputField.value = null;
        }
    }

    document.addEventListener("click", function (e) {
        if (e.target !== addressInputField) {
            closeDropDownList();
        } else if (!containerElement.querySelector(".autocomplete-items")) {
            // open dropdown list again
            var event = document.createEvent('Event');
            event.initEvent('input', true, true);
            addressInputField.dispatchEvent(event);
        }
    });
}

addressAutocomplete(document.getElementById("autocomplete-container"), (data) => {
    console.log("Selected option: ");
    console.log(data);
});

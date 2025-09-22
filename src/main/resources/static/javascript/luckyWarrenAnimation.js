const buttonContainer = document.getElementById("kenoGrid");

export function animation(selectedNumbers) {
    createCard()
}

function createCard() {
    let card = document.createElement("div")
    card.setAttribute("class", "card")
    return card
}
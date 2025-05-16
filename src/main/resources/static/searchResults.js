function handlePageJumpValidation() {
    const input = document.getElementById('pageInput');
    // Chatgpt for use of raw value checking for e.g '8h' on input
    const rawValue = input.value.trim();
    const page = parseInt(rawValue,10);
    const maxPage = parseInt(input.getAttribute('max'),10);
    const userId = input.dataset.userId;
    const recordId = input.dataset.recordId;
    const searchString = input.dataset.searchString || '';

    const params = new URLSearchParams(window.location.search);
    const pageSize = parseInt(params.get('pageSize'),10) || 6;
    const urlPrefix = document.head.getAttribute('data-context-path');

    if (!/^\d+$/.test(rawValue) || isNaN(page) || page <= 0 || page > maxPage + 1) {
        const errorText = `(1 to ${maxPage+1}).`;
        document.getElementById("modalBodyText").innerText = errorText;
        // redirection to valid input
        const errorPageJumpModal = new bootstrap.Modal(document.getElementById('errorPageJumpModal'));
        errorPageJumpModal.show();
    } else {
        const contextPath = window.location.pathname.split('/')[1];
        const prefix = contextPath === "test" || contextPath === "prod" ? `/${contextPath}` : "";
        if (document.getElementById("allRenovations")) {
            window.location.href = `${prefix}/renovation/all/${userId}?pageNo=${(page - 1)}&pageSize=${pageSize}`;
        } else if (document.getElementById("viewRenovations")) {
            window.location.href = `${prefix}/renovation/${userId}/view/${recordId}?pageNo=${(page - 1)}&pageSize=${pageSize}`;
        } else {
            window.location.href = `${prefix}/renovation/search/${userId}?pageNo=${(page - 1)}&pageSize=${pageSize}&searchString=${encodeURIComponent(searchString)}`;
        }
    }
    const errorPageJumpModal = new bootstrap.Modal(document.getElementById('errorPageJumpModal'));
    errorPageJumpModal.show();
}

document.addEventListener("DOMContentLoaded", function () {
    const input = document.getElementById('pageInput');
    const button = document.getElementById('goButton');

    input.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            handlePageJumpValidation();
        }
    });

    button.addEventListener('click', function () {
        handlePageJumpValidation();
    });
});

// Function to get the total height of the given elements
// param: components we want to know the height of
// returns/calculate: integer of the sum of heights
function getTotalHeight(selectors) {
    return selectors.reduce((sum, sel) => {
        const el = document.querySelector(sel);
        return el
            ? sum + el.getBoundingClientRect().height
            : sum;
    }, 0);
}

// waits for ms time, before resizing, and clearing/starting timeout again
function debounce(fn, ms) {
    let t;
    return () => {
        clearTimeout(t);
        t = setTimeout(fn, ms);
    };
}

// Recalculates the page size
function recalcPageSize() {
    // This refers to the grid the renovation cards are displayed in
    const grid = document.querySelector('.row.row-cols-1');
    if (!grid) return;

    const fixedSelectors = [
        'header.custom-nav-bar',                // navbar
        '#searchHeader',                        // header with text "search results for..."
        '.d-flex.justify-content-center.mt-3',  // pagination container buttons and search number input

        // view page wrappers
        '.d-flex.justify-content-center.align-items-start',   // the outer flex wrapper
        '#renovationDetailsSection',                          // the container-fluid around details
        '.d-flex.align-items-center.justify-content-between.mb-3', // title + edit/add bar
        '.d-flex.align-items-center.gap-3',                   // edit/add buttons row

        // the tabs and their content wrapper
        '.nav.nav-tabs',                                      // the tab buttons
        '#recordTabsContent',                                 // the tab-content container
        '#tasks',
    ];

    // Gets the total height of the fixed elements on the screen - elements above
    const fixedH = getTotalHeight(fixedSelectors) + 100;

    const viewportH = window.innerHeight;
    const availableH = viewportH - fixedH;

    // Gets the card height accounting for margins
    const card = grid.querySelector('.card');
    if (!card) return;
    const cs = getComputedStyle(card);
    const cardFullH = card.offsetHeight
        + parseFloat(cs.marginTop)
        + parseFloat(cs.marginBottom);

    // Calculates the number of rows that fit the screen vertically
    const rowsThatFit = Math.max(1, Math.floor(availableH / cardFullH));

    // Gets the windows width, calculates how many columns would fit
    const w = window.innerWidth;
    let cols;
    if (w >= 1200)          cols = 3;
    else if (w >= 768)      cols = 2;
    else                    cols = 1;

    // Calculates the number of desired pagesize ( number of reno cards on screen )
    const desired = parseInt((rowsThatFit * cols).toString(), 10);

    // Adds the pageSize to the url, to be caught from the controller method
    //      that retrieves x number of renovations to display
    const params = new URLSearchParams(window.location.search);
    const current = parseInt(params.get('pageSize') || '0', 10);
    const initial = parseInt(grid.dataset.initPagesize || '0', 10);

    // if the current pageSize != the desired number, set the new page size
    if (desired !== initial && current !== desired) {
        params.set('pageSize', desired.toString());
        window.location.search = params.toString();
    }
}

// Wait till all DOM content has loaded before calculating the page size
window.addEventListener('DOMContentLoaded', recalcPageSize);
// Waits for 300ms before recalculating the pageSize, given a window resize event has occurred
window.addEventListener('resize', debounce(recalcPageSize, 300));
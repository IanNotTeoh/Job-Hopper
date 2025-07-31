document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("post-job-form");
    form.addEventListener("submit", (e) => {
        const points = document.getElementById("jobPoints").value.trim()
        const workers = document.getElementById("numWorkers").value.trim()
        const city = document.getElementById("city")
        const cityError = document.getElementById("clientSideCityErrorMessage")
        const WorkerError = document.getElementById("clientSideWorkerErrorMessage")
        const pointsError = document.getElementById("clientSidePointsErrorMessage")
        const workerErrorBox = document.getElementById("clientSideWorkerErrorBox")
        const pointErrorBox = document.getElementById("clientSidePointErrorBox");
        const cityErrorBox = document.getElementById("clientSideCityErrorBox")
        let pointErrorPresent = false;
        let hasError = false
        let cityErrorPresent = false
        console.log(city + "city yeii")
        let workerErrorPresent = false

        if (!city|| !city.value.trim()) {
            cityErrorBox.classList.remove('d-none');
            cityError.innerHTML = "<div>City cannot be empty</div>"
            hasError = true;
            cityErrorPresent = true;
        }
        if (city.value.trim().length > 50) {
            cityErrorBox.classList.remove('d-none');
            cityError.innerHTML = "<div>City cannot be longer than 50 characters</div>"
            hasError = true;
            cityErrorPresent = true;
        }
        if (!cityErrorPresent) {
            cityErrorBox.classList.add('d-none');
            cityError.textContent = " ";
        }

        if (workers == null || isNaN(workers)) {
            workerErrorBox.classList.remove('d-none');
            WorkerError.innerHTML = "<div>Number of people cannot be empty.</div>"
            hasError = true;
            workerErrorPresent = true;

        }
        if (!/^\d+$/.test(workers)) {
            workerErrorBox.classList.remove('d-none');
            WorkerError.innerHTML = "<div>Number of people contains invalid characters.</div>"
            hasError = true;
            workerErrorPresent = true;
        }

        if (parseInt(workers) < 1 || parseInt(workers) > 100) {
            workerErrorBox.classList.remove('d-none');
            WorkerError.innerHTML = "<div>Number of people must be between 1 and 100 (inclusive).</div>"
            hasError = true;
            workerErrorPresent = true;
        }
        if (!workerErrorPresent) {
            workerErrorBox.classList.add('d-none');
            WorkerError.textContent = " ";
        }

        if (points == null || isNaN(points)) {
            pointErrorBox.classList.remove('d-none');
            pointsError.innerHTML = "<div> Number of points cannot be empty.</div>"
            hasError = true;
            pointErrorPresent = true;


        }
        if (!/^\d+$/.test(points)) {
            pointErrorBox.classList.remove('d-none');
            pointsError.innerHTML = "<div>Number of points contains invalid characters.</div>"
            hasError = true;
            pointErrorPresent = true;

        }

        if (parseInt(points) < 1 || parseInt(points) > 100) {
            pointErrorBox.classList.remove('d-none');
            pointsError.innerHTML = "<div>Number of points must be between 1 and 100 (inclusive).</div>"
            hasError = true;
            pointErrorPresent = true;
        }
        if (!pointErrorPresent) {
            pointErrorBox.classList.add('d-none');
            pointsError.textContent = " ";
        }

        if (hasError) {
            e.preventDefault();
        }


    })
});
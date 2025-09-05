//  display the file name when a file is selected
function displayFileName() {
    var input = document.getElementById('image');
    var fileName = input.files[0]?.name || "No file selected";
    document.getElementById('fileName').innerText = "Selected file: " + fileName;
}
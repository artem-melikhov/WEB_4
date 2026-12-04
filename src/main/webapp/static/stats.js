const clearButton = document.getElementById("clear-button");
const clearDialog = document.getElementById("clear-dialog");
const cancelButton = document.getElementById("cancel-clear");
const confirmButton = document.getElementById("confirm-clear");
const clearForm = document.getElementById("clear-form");

clearButton.addEventListener("click", function () {
  clearDialog.showModal();
});

cancelButton.addEventListener("click", function () {
  clearDialog.close();
});

clearDialog.addEventListener("close", function () {
  clearButton.focus();
});

clearForm.addEventListener("submit", function (event) {
  if (confirmButton.disabled) {
    event.preventDefault();
    return;
  }
  confirmButton.disabled = true;
});

window.addEventListener("pageshow", function () {
  confirmButton.disabled = false;
  clearDialog.close();
});

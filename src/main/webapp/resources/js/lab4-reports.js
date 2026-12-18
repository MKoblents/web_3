{
    const dialog = document.getElementById("clearReportsDialog");
    const openButton = document.getElementById("clearButton");
    const cancelButton = document.getElementById("cancelClearButton");

    openButton.addEventListener("click", () => dialog.showModal());
    cancelButton.addEventListener("click", () => dialog.close());
}

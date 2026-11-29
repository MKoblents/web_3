function selectY(checkbox) {
    const selector = checkbox.closest(".y-selector");
    const hidden = selector.querySelector('input[type="hidden"]');
    const checkboxes = selector.querySelectorAll(".y-checkbox");

    if (checkbox.checked) {
        for (const item of checkboxes) {
            if (item !== checkbox) {
                item.checked = false;
            }
        }

        hidden.value = checkbox.value;
    } else {
        hidden.value = "";
    }

    const error = selector.querySelector(".y-client-error");

    error.textContent = "";
    selector.classList.remove("invalid-input");
    selector.setAttribute("aria-invalid", "false");
}

function initializeYSelectors() {
    const selectors = document.querySelectorAll(".y-selector");

    for (const selector of selectors) {
        const hidden = selector.querySelector('input[type="hidden"]');
        const checkboxes = selector.querySelectorAll(".y-checkbox");

        for (const checkbox of checkboxes) {
            checkbox.checked = hidden.value !== "" &&
                Number(checkbox.value) === Number(hidden.value);
        }
    }
}

document.addEventListener("DOMContentLoaded", initializeYSelectors);
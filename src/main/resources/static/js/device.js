document.addEventListener("DOMContentLoaded", function () {
    const categoryInput = document.getElementById("category");

    const categorySections = document.querySelectorAll(
        ".device-category-section"
    );

    function updateCategoryFields() {

        if (!categoryInput) {
            return;
        }

        const selectedCategory = categoryInput.value;

        categorySections.forEach(function (section) {

            const isActive =
                section.dataset.category === selectedCategory;

            section.hidden = !isActive;

            const fields = section.querySelectorAll(
                "input, select, textarea"
            );

            fields.forEach(function (field) {

                field.disabled = !isActive;

                field.required =
                    isActive &&
                    field.dataset.required === "true";

            });

        });

    }

    if (categoryInput) {

        categoryInput.addEventListener(
            "change",
            updateCategoryFields
        );

        updateCategoryFields();

    }

    // ==================================================
    // DELETE CONFIRMATION
    // ==================================================

    const deleteForms = document.querySelectorAll(
        ".delete-device-form"
    );

    deleteForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to delete this device?\n\n" +
                "Its readings, events, triggers, actions and " +
                "associated rule relationships will also be deleted.\n\n" +
                "This operation cannot be undone."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

});
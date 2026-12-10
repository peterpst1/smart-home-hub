document.addEventListener("DOMContentLoaded", function () {

    // CUSTOMER DELETION CONFIRMATION

    const deleteCustomerForms = document.querySelectorAll(
        ".delete-customer-form"
    );

    deleteCustomerForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to delete this customer? " +
                "This action cannot be undone."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // HUB DELETION CONFIRMATION

    const deleteHubForms = document.querySelectorAll(
        ".delete-hub-form"
    );

    deleteHubForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to delete this hub " +
                "and its subscription? " +
                "This action cannot be undone."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // CHANGE SUBSCRIPTION PLAN MODAL

    const changePlanModal = document.getElementById(
        "changePlanModal"
    );

    if (changePlanModal) {

        changePlanModal.addEventListener(
            "show.bs.modal",
            function (event) {

                const button = event.relatedTarget;

                if (!button) {
                    return;
                }

                const form = document.getElementById(
                    "changePlanForm"
                );

                const hubId = document.getElementById(
                    "changeHubId"
                );

                const customer = document.getElementById(
                    "changeCustomer"
                );

                const location = document.getElementById(
                    "changeLocation"
                );

                const plan = document.getElementById(
                    "changePlan"
                );

                form.action = button.dataset.url;

                hubId.value = "#" + button.dataset.hid;

                customer.value = button.dataset.customer;

                location.value = button.dataset.location;

                plan.value = button.dataset.pid;

            }
        );

    }

});
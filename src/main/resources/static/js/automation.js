document.addEventListener("DOMContentLoaded", function () {

    // RULE DELETION

    const deleteRuleForms =
        document.querySelectorAll(".delete-rule-form");

    deleteRuleForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to delete this rule?\n\n" +
                "All trigger and action associations will be removed.\n" +
                "The triggers and actions themselves will not be deleted."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // TRIGGER DELETION

    const deleteTriggerForms =
        document.querySelectorAll(".delete-trigger-form");

    deleteTriggerForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to permanently delete this trigger?\n\n" +
                "Its association with the rule will also be removed."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // ACTION DELETION

    const deleteActionForms =
        document.querySelectorAll(".delete-action-form");

    deleteActionForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Are you sure you want to permanently delete this action?\n\n" +
                "Its association with the rule will also be removed."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // TRIGGER DISASSOCIATION

    const disassociateTriggerForms =
        document.querySelectorAll(".disassociate-trigger-form");

    disassociateTriggerForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Remove this trigger from the rule?\n\n" +
                "The trigger itself will not be deleted."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // ACTION DISASSOCIATION

    const disassociateActionForms =
        document.querySelectorAll(".disassociate-action-form");

    disassociateActionForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = window.confirm(
                "Remove this action from the rule?\n\n" +
                "The action itself will not be deleted."
            );

            if (!confirmed) {
                event.preventDefault();
            }

        });

    });

    // EDIT TRIGGER MODAL

    const editTriggerModal =
        document.getElementById("editTriggerModal");

    if (editTriggerModal) {

        editTriggerModal.addEventListener(
            "show.bs.modal",
            function (event) {

                const button = event.relatedTarget;

                if (!button) {
                    return;
                }

                const form =
                    document.getElementById("editTriggerForm");

                const conditionInput =
                    document.getElementById("editTriggerCondition");

                const deviceInput =
                    document.getElementById("editTriggerDevice");

                const sharedWarning =
                    document.getElementById("sharedTriggerWarning");

                form.action = button.dataset.url;

                conditionInput.value = button.dataset.condition;

                deviceInput.value = button.dataset.did;

                sharedWarning.hidden =
                    Number(button.dataset.ruleCount) <= 1;

            }
        );

    }

    // EDIT ACTION MODAL

    const editActionModal =
        document.getElementById("editActionModal");

    if (editActionModal) {

        editActionModal.addEventListener(
            "show.bs.modal",
            function (event) {

                const button = event.relatedTarget;

                if (!button) {
                    return;
                }

                const form =
                    document.getElementById("editActionForm");

                const actionTypeInput =
                    document.getElementById("editActionType");

                const deviceInput =
                    document.getElementById("editActionDevice");

                const sharedWarning =
                    document.getElementById("sharedActionWarning");

                form.action = button.dataset.url;

                actionTypeInput.value = button.dataset.actiontype;

                deviceInput.value = button.dataset.did;

                sharedWarning.hidden =
                    Number(button.dataset.ruleCount) <= 1;

            }
        );

    }

});
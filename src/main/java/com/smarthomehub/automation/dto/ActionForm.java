package com.smarthomehub.automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ActionForm {

    @NotBlank(message = "Action type is required")
    @Size(
        max = 100,
        message = "Action type must not exceed 100 characters"
    )
    private String actiontype;

    @NotNull(message = "Device is required")
    @Positive(message = "Invalid device ID")
    private Long did;

    public ActionForm() {
    }

    public String getActiontype() {
        return actiontype;
    }

    public void setActiontype(String actiontype) {
        this.actiontype = actiontype;
    }

    public Long getDid() {
        return did;
    }

    public void setDid(Long did) {
        this.did = did;
    }
}
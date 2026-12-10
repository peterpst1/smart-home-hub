package com.smarthomehub.automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class TriggerForm {

    @NotBlank(message = "Trigger condition is required")
    @Size(
        max = 255,
        message = "Trigger condition must not exceed 255 characters"
    )
    private String triggerCondition;

    @NotNull(message = "Device is required")
    @Positive(message = "Invalid device ID")
    private Long did;

    public TriggerForm() {
    }

    public String getTriggerCondition() {
        return triggerCondition;
    }

    public void setTriggerCondition(String triggerCondition) {
        this.triggerCondition = triggerCondition;
    }

    public Long getDid() {
        return did;
    }

    public void setDid(Long did) {
        this.did = did;
    }
}
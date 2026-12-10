package com.smarthomehub.customer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SubscriptionForm {

    @NotNull(message = "Please select a subscription plan")
    @Positive(message = "Invalid subscription plan ID")
    private Long pid;

    public SubscriptionForm() {
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }
}
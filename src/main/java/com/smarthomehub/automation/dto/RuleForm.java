package com.smarthomehub.automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class RuleForm {

    @NotBlank(message = "Rule name is required")
    @Size(
        max = 100,
        message = "Rule name must not exceed 100 characters"
    )
    private String rname;

    @NotNull(message = "Hub is required")
    @Positive(message = "Invalid hub ID")
    private Long hid;

    public RuleForm() {
    }

    public String getRname() {
        return rname;
    }

    public void setRname(String rname) {
        this.rname = rname;
    }

    public Long getHid() {
        return hid;
    }

    public void setHid(Long hid) {
        this.hid = hid;
    }
}
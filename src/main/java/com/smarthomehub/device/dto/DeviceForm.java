package com.smarthomehub.device.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class DeviceForm {
    @NotBlank(message = "Device name is required")
    @Size(max = 100)
    private String devname;

    @NotBlank(message = "Status is required")
    @Pattern(
            regexp = "ONLINE|OFFLINE",
            message = "Invalid device status"
    )
    private String status = "OFFLINE";

    @NotBlank(message = "Category is required")
    @Pattern(
            regexp = "CAMERA|LOCK|THERMOSTAT",
            message = "Invalid device category"
    )
    private String category;

    @NotNull(message = "Hub is required")
    @Positive(message = "Invalid hub ID")
    private Long hid;

    // Smart camera attributes

    @Size(max = 30)
    private String resolution;

    @DecimalMin(value = "0", inclusive = false)
    @DecimalMax("360")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal viewfield;

    // Smart lock attributes

    @Size(max = 50)
    private String locktype;

    @DecimalMin("0")
    @DecimalMax("100")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal batterylevel;

    // Thermostat attributes

    @Digits(integer = 4, fraction = 2)
    private BigDecimal mintemp;

    @Digits(integer = 4, fraction = 2)
    private BigDecimal maxtemp;

    public DeviceForm() {
    }

    public String getDevname() {
        return devname;
    }

    public void setDevname(String devname) {
        this.devname = devname;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getHid() {
        return hid;
    }

    public void setHid(Long hid) {
        this.hid = hid;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public BigDecimal getViewfield() {
        return viewfield;
    }

    public void setViewfield(BigDecimal viewfield) {
        this.viewfield = viewfield;
    }

    public String getLocktype() {
        return locktype;
    }

    public void setLocktype(String locktype) {
        this.locktype = locktype;
    }

    public BigDecimal getBatterylevel() {
        return batterylevel;
    }

    public void setBatterylevel(BigDecimal batterylevel) {
        this.batterylevel = batterylevel;
    }

    public BigDecimal getMintemp() {
        return mintemp;
    }

    public void setMintemp(BigDecimal mintemp) {
        this.mintemp = mintemp;
    }

    public BigDecimal getMaxtemp() {
        return maxtemp;
    }

    public void setMaxtemp(BigDecimal maxtemp) {
        this.maxtemp = maxtemp;
    }
}
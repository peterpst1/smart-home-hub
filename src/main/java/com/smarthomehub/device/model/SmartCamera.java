package com.smarthomehub.device.model;

import java.math.BigDecimal;

public class SmartCamera extends Device {

    private String resolution;
    private BigDecimal viewfield;

    public SmartCamera() {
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
}
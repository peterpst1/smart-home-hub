package com.smarthomehub.device.model;

import java.math.BigDecimal;

public class Thermostat extends Device {

    private BigDecimal mintemp;
    private BigDecimal maxtemp;

    public Thermostat() {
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
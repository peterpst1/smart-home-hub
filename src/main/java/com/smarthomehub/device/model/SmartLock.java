package com.smarthomehub.device.model;

import java.math.BigDecimal;

public class SmartLock extends Device {

    private String locktype;
    private BigDecimal batterylevel;

    public SmartLock() {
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
}
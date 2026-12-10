package com.smarthomehub.customer.model;

import java.math.BigDecimal;

public class Plan {

    private Long pid;
    private String pname;
    private BigDecimal cost;

    private Long hubCount;

    public Plan() {
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public String getPname() {
        return pname;
    }

    public void setPname(String pname) {
        this.pname = pname;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public Long getHubCount() {
        return hubCount;
    }

    public void setHubCount(Long hubCount) {
        this.hubCount = hubCount;
    }
}
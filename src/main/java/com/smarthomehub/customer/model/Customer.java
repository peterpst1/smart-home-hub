package com.smarthomehub.customer.model;

import java.math.BigDecimal;

public class Customer {

    private Long cid;
    private String name;
    private String address;
    private String email;

    private String status;
    private Long hubCount;
    private BigDecimal monthlyCost;

    public Customer() {
    }

    public Long getCid() {
        return cid;
    }

    public void setCid(Long cid) {
        this.cid = cid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getHubCount() {
        return hubCount;
    }

    public void setHubCount(Long hubCount) {
        this.hubCount = hubCount;
    }

    public BigDecimal getMonthlyCost() {
        return monthlyCost;
    }

    public void setMonthlyCost(BigDecimal monthlyCost) {
        this.monthlyCost = monthlyCost;
    }
}
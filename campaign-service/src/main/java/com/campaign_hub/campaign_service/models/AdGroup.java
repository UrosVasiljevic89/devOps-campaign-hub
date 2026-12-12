package com.campaign_hub.campaign_service.models;

import java.math.BigDecimal;

public class AdGroup {

    private Long adGroupId;
    private String name;
    private boolean active;
    private BigDecimal dailyBudget;

    public AdGroup() {}

    public AdGroup(String name, boolean active, BigDecimal dailyBudget) {
        this.name = name;
        this.active = active;
        this.dailyBudget = dailyBudget;
    }

    public Long getAdGroupId() { return adGroupId; }
    public void setAdGroupId(Long adGroupId) { this.adGroupId = adGroupId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public BigDecimal getDailyBudget() { return dailyBudget; }
    public void setDailyBudget(BigDecimal dailyBudget) { this.dailyBudget = dailyBudget; }
}
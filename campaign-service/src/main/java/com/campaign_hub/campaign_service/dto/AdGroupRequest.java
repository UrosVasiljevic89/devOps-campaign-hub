package com.campaign_hub.campaign_service.dto;

import com.campaign_hub.campaign_service.models.AdGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AdGroupRequest(
        @NotBlank String name,
        Boolean active,
        @NotNull @Positive BigDecimal dailyBudget
) {
    public AdGroup toEntity() {
        return new AdGroup(name, active == null || active, dailyBudget);
    }
}
package com.campaign_hub.client_service.dto;

import com.campaign_hub.client_service.models.Contract;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractRequest(
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @Positive BigDecimal monthlyRetainer
) {
    public Contract toEntity() {
        return new Contract(startDate, endDate, monthlyRetainer);
    }
}
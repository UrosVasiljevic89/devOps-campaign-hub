package com.campaign_hub.client_service.dto;

import com.campaign_hub.client_service.models.Client;
import com.campaign_hub.client_service.models.ClientStatus;
import com.campaign_hub.client_service.models.Industry;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ClientRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "\\d{9}", message = "PIB mora imati tačno 9 cifara") String taxId,
        @Email String email,
        Industry industry,
        ClientStatus status
) {
    public Client toEntity() {
        Client client = new Client();
        client.setName(name);
        client.setTaxId(taxId);
        client.setEmail(email);
        client.setIndustry(industry);
        client.setStatus(status);
        return client;
    }
}
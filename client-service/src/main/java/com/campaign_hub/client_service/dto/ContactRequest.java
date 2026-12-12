package com.campaign_hub.client_service.dto;

import com.campaign_hub.client_service.models.ContactPerson;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactRequest(
        @NotBlank String fullName,
        String role,
        @Email String email,
        String phone,
        boolean primary
) {
    public ContactPerson toEntity() {
        return new ContactPerson(fullName, role, email, phone, primary);
    }
}
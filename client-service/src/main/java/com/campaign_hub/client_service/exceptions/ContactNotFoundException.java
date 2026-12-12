package com.campaign_hub.client_service.exceptions;

public class ContactNotFoundException extends RuntimeException {
    public ContactNotFoundException(Long clientId, Long contactId) {
        super("Klijent " + clientId + " nema kontakt osobu sa ID " + contactId);
    }
}
package com.campaign_hub.client_service.exceptions;

public class ClientRuleViolationException extends RuntimeException {
    public ClientRuleViolationException(String message) {
        super(message);
    }
}
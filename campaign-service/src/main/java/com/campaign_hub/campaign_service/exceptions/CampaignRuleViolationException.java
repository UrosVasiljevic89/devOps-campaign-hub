package com.campaign_hub.campaign_service.exceptions;

public class CampaignRuleViolationException extends RuntimeException {
    public CampaignRuleViolationException(String message) {
        super(message);
    }
}
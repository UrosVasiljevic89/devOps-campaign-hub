package com.campaign_hub.campaign_service.messaging;

import java.math.BigDecimal;

public record CampaignCreatedEvent(
        Long campaignId,
        Long clientId,
        String name,
        String channel,
        BigDecimal budget
) {
}
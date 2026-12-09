package com.campaign_hub.campaign_service.messaging;

import com.campaign_hub.campaign_service.models.Campaign;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class CampaignEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CampaignEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public CampaignEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCampaignCreated(Campaign campaign) {
        CampaignCreatedEvent event = new CampaignCreatedEvent(
                campaign.getCampaignId(),
                campaign.getClientId(),
                campaign.getName(),
                campaign.getChannel().name(),
                campaign.getBudget());
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.CAMPAIGN_CREATED_KEY, event);
            log.info("Objavljen događaj CampaignCreated campaignId={}", campaign.getCampaignId());
        } catch (AmqpException ex) {
            log.warn("Događaj CampaignCreated nije objavljen za campaignId={}: {}",
                    campaign.getCampaignId(), ex.getMessage());
        }
    }
}
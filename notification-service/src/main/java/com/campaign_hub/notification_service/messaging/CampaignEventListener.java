package com.campaign_hub.notification_service.messaging;

import com.campaign_hub.notification_service.models.Notification;
import com.campaign_hub.notification_service.models.NotificationType;
import com.campaign_hub.notification_service.services.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CampaignEventListener {

    private static final Logger log = LoggerFactory.getLogger(CampaignEventListener.class);

    private final NotificationService notificationService;
    private final String teamEmail;

    public CampaignEventListener(NotificationService notificationService,
                                 @Value("${notification.team-email}") String teamEmail) {
        this.notificationService = notificationService;
        this.teamEmail = teamEmail;
    }

    @RabbitListener(queues = RabbitConfig.CAMPAIGN_CREATED_QUEUE)
    public void onCampaignCreated(CampaignCreatedEvent event) {
        log.info("Primljen događaj CampaignCreated campaignId={}", event.campaignId());
        String message = "Kreirana kampanja \"" + event.name() + "\" (" + event.channel()
                + ", budžet " + event.budget() + ") za klijenta " + event.clientId();
        notificationService.send(new Notification(NotificationType.CAMPAIGN_CREATED, teamEmail, message));
    }
}
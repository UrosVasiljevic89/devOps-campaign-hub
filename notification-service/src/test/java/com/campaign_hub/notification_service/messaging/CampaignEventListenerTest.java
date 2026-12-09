package com.campaign_hub.notification_service.messaging;

import com.campaign_hub.notification_service.models.Notification;
import com.campaign_hub.notification_service.models.NotificationType;
import com.campaign_hub.notification_service.services.NotificationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CampaignEventListenerTest {

    private final NotificationService notificationService = mock(NotificationService.class);
    private final CampaignEventListener listener =
            new CampaignEventListener(notificationService, "tim@campaign-hub.com");

    @Test
    void onCampaignCreated_sendsCampaignCreatedNotificationToTeam() {
        CampaignCreatedEvent event =
                new CampaignCreatedEvent(7L, 1L, "Black Friday", "META_ADS", new BigDecimal("500"));

        listener.onCampaignCreated(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService).send(captor.capture());
        Notification sent = captor.getValue();
        assertEquals(NotificationType.CAMPAIGN_CREATED, sent.getType());
        assertEquals("tim@campaign-hub.com", sent.getRecipient());
        assertTrue(sent.getMessage().contains("Black Friday"));
    }
}
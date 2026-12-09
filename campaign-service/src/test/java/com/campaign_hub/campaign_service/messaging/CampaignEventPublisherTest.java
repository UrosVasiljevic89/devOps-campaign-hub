package com.campaign_hub.campaign_service.messaging;

import com.campaign_hub.campaign_service.models.Campaign;
import com.campaign_hub.campaign_service.models.Channel;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.net.ConnectException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CampaignEventPublisherTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final CampaignEventPublisher publisher = new CampaignEventPublisher(rabbitTemplate);

    private Campaign savedCampaign() {
        Campaign campaign = new Campaign(1L, "Black Friday", Channel.META_ADS, new BigDecimal("500"));
        campaign.setCampaignId(7L);
        return campaign;
    }

    @Test
    void publishCampaignCreated_sendsEventToExchangeWithRoutingKey() {
        publisher.publishCampaignCreated(savedCampaign());

        ArgumentCaptor<CampaignCreatedEvent> captor = ArgumentCaptor.forClass(CampaignCreatedEvent.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitConfig.EXCHANGE),
                eq(RabbitConfig.CAMPAIGN_CREATED_KEY), captor.capture());

        CampaignCreatedEvent event = captor.getValue();
        assertEquals(7L, event.campaignId());
        assertEquals(1L, event.clientId());
        assertEquals("Black Friday", event.name());
        assertEquals("META_ADS", event.channel());
        assertEquals(new BigDecimal("500"), event.budget());
    }

    @Test
    void publishCampaignCreated_doesNotThrow_whenBrokerIsDown() {
        doThrow(new AmqpConnectException(new ConnectException("Connection refused")))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        assertDoesNotThrow(() -> publisher.publishCampaignCreated(savedCampaign()));
    }
}
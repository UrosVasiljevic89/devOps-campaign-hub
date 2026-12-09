package com.campaign_hub.notification_service.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "campaign-hub.events";
    public static final String CAMPAIGN_CREATED_KEY = "campaign.created";
    public static final String CAMPAIGN_CREATED_QUEUE = "notification.campaign-created";

    @Bean
    public TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue campaignCreatedQueue() {
        return new Queue(CAMPAIGN_CREATED_QUEUE, true);
    }

    @Bean
    public Binding campaignCreatedBinding(Queue campaignCreatedQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(campaignCreatedQueue).to(eventsExchange).with(CAMPAIGN_CREATED_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
package com.tcg.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcg.common.messaging.DomainEventPublisher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** RabbitMQ infrastructure kept outside business modules for easy broker replacement. */
@Configuration
@ConditionalOnProperty(prefix = "tcg.messaging", name = "provider", havingValue = "rabbit",
        matchIfMissing = true)
public class RabbitMessagingConfiguration {

    public static final String DOMAIN_EVENT_EXCHANGE = "tcg.domain-event.exchange";
    public static final String NOTIFICATION_QUEUE = "tcg.notification.queue";
    public static final String STATISTICS_QUEUE = "tcg.statistics.queue";

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public TopicExchange domainEventExchange() {
        return new TopicExchange(DOMAIN_EVENT_EXCHANGE, true, false);
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public Queue statisticsQueue() {
        return new Queue(STATISTICS_QUEUE, true);
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public Binding notificationBinding(@Qualifier("notificationQueue") Queue notificationQueue,
                                       TopicExchange domainEventExchange) {
        return BindingBuilder.bind(notificationQueue).to(domainEventExchange).with("#");
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public Binding statisticsBinding(@Qualifier("statisticsQueue") Queue statisticsQueue,
                                     TopicExchange domainEventExchange) {
        return BindingBuilder.bind(statisticsQueue).to(domainEventExchange).with("#");
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public MessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "true")
    public DomainEventPublisher rabbitDomainEventPublisher(RabbitTemplate rabbitTemplate) {
        return new RabbitDomainEventPublisher(rabbitTemplate, DOMAIN_EVENT_EXCHANGE);
    }

}

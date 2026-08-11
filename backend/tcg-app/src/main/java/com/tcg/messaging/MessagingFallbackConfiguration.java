package com.tcg.messaging;

import com.tcg.common.messaging.DomainEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides a no-op publisher when messaging is intentionally disabled. */
@Slf4j
@Configuration
public class MessagingFallbackConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "tcg.messaging", name = "enabled", havingValue = "false",
            matchIfMissing = true)
    public DomainEventPublisher disabledDomainEventPublisher() {
        return event -> log.debug("消息功能未启用，忽略领域事件: type={}, eventId={}",
                event.eventType(), event.eventId());
    }
}

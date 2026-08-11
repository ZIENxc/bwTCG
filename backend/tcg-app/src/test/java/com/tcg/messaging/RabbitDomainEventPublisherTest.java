package com.tcg.messaging;

import com.tcg.common.messaging.DomainEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class RabbitDomainEventPublisherTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final RabbitDomainEventPublisher publisher =
            new RabbitDomainEventPublisher(rabbitTemplate, "test.exchange");

    @AfterEach
    void cleanTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void sendsImmediatelyWithoutTransaction() {
        DomainEvent event = event();

        publisher.publish(event);

        verify(rabbitTemplate).convertAndSend(eq("test.exchange"), eq("order.created"),
                eq(event), any(MessagePostProcessor.class));
    }

    @Test
    void sendsOnlyAfterTransactionCommit() {
        DomainEvent event = event();
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(event);

        verify(rabbitTemplate, never()).convertAndSend(any(), any(), any(Object.class),
                any(MessagePostProcessor.class));
        for (TransactionSynchronization synchronization
                : TransactionSynchronizationManager.getSynchronizations()) {
            synchronization.afterCommit();
        }
        verify(rabbitTemplate).convertAndSend(eq("test.exchange"), eq("order.created"),
                eq(event), any(MessagePostProcessor.class));
    }

    private DomainEvent event() {
        return DomainEvent.create("order.created", "order", 1L, Map.of("orderId", 1L));
    }
}

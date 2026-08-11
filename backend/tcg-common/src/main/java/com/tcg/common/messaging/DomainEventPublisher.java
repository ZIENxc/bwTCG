package com.tcg.common.messaging;

/**
 * Publishes domain events after the current database transaction commits.
 * Implementations may use RabbitMQ, RocketMQ or another message broker.
 */
@FunctionalInterface
public interface DomainEventPublisher {

    /**
     * Publishes an event after commit, or immediately when no transaction is active.
     *
     * @param event domain event
     */
    void publish(DomainEvent event);
}

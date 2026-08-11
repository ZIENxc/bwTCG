package com.tcg.common.messaging;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Broker-neutral domain event passed between business modules and messaging adapters.
 *
 * @param eventId unique event identifier used by consumers for idempotency
 * @param eventType stable event type, for example {@code order.created}
 * @param aggregateType aggregate category, for example {@code order}
 * @param aggregateId aggregate identifier
 * @param occurredAt event creation time
 * @param payload event data
 */
public record DomainEvent(String eventId, String eventType, String aggregateType,
                          String aggregateId, LocalDateTime occurredAt,
                          Map<String, Object> payload) implements Serializable {

    public DomainEvent {
        payload = payload == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(payload));
    }

    public static DomainEvent create(String eventType, String aggregateType,
                                     Object aggregateId, Map<String, Object> payload) {
        return new DomainEvent(UUID.randomUUID().toString(), eventType, aggregateType,
                String.valueOf(aggregateId), LocalDateTime.now(), payload);
    }
}

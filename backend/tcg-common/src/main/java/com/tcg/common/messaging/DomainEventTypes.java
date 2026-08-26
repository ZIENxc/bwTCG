package com.tcg.common.messaging;

/** Stable event names shared by producers and consumers. */
public final class DomainEventTypes {

    public static final String ORDER_CREATED = "order.created";
    public static final String ORDER_PAID = "order.paid";
    public static final String ORDER_CANCELED = "order.canceled";
    public static final String EXCHANGE_CREATED = "exchange.created";
    public static final String EXCHANGE_SHIPPED = "exchange.shipped";
    public static final String EXCHANGE_COMPLETED = "exchange.completed";
    public static final String ACTIVITY_ENROLLED = "activity.enrolled";
    public static final String ACTIVITY_CHECKED_IN = "activity.checked-in";
    public static final String LOTTERY_DRAWN = "lottery.drawn";

    private DomainEventTypes() {
    }
}

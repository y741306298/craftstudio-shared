package com.piliofpala.craftstudio.shared.domain.base.event;

import java.util.Date;
import java.util.UUID;

public class DomainEvent {
    private final String eventId;
    private final Date occurredTime;

    public DomainEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredTime = new Date();
    }

    public String getEventId() {
        return eventId;
    }

    public Date getOccurredTime() {
        return occurredTime;
    }
}
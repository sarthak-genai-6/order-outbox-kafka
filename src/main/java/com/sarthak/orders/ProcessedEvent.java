package com.sarthak.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

/** Remembers which events were already handled, so a redelivery has no effect. */
@Entity
public class ProcessedEvent {

    @Id
    private UUID eventId;

    protected ProcessedEvent() {
    }

    public ProcessedEvent(UUID eventId) {
        this.eventId = eventId;
    }
}

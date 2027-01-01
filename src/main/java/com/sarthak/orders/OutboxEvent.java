package com.sarthak.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** An event waiting to be sent to Kafka, stored in the same transaction as the order. */
@Entity
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String messageKey;
    @Column(length = 2000)
    private String payload;
    private Instant publishedAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(String messageKey, String payload) {
        this.messageKey = messageKey;
        this.payload = payload;
    }

    public void markPublished(Instant when) {
        this.publishedAt = when;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public String getPayload() {
        return payload;
    }
}

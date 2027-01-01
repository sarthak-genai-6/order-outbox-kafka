package com.sarthak.orders;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public OutboxPublisher(OutboxRepository outbox, KafkaTemplate<String, String> kafka,
                           @Value("${orders.topic}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.topic = topic;
    }

    /**
     * At-least-once: an event is marked only after the broker acknowledges it. A failure
     * rolls back the batch, which is sent again on the next run; the consumer drops repeats.
     */
    @Scheduled(fixedDelayString = "${orders.outbox-poll-ms}")
    @Transactional(rollbackFor = Exception.class)
    public void publishPending() throws Exception {
        for (OutboxEvent event : outbox.findTop50ByPublishedAtIsNullOrderById()) {
            kafka.send(topic, event.getMessageKey(), event.getPayload()).get(10, TimeUnit.SECONDS);
            event.markPublished(Instant.now());
        }
    }
}

package com.sarthak.orders;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final PurchaseOrderRepository orders;
    private final OutboxRepository outbox;
    private final ObjectMapper json;

    public OrderService(PurchaseOrderRepository orders, OutboxRepository outbox, ObjectMapper json) {
        this.orders = orders;
        this.outbox = outbox;
        this.json = json;
    }

    /** Saves the order and its event together: either both are stored or neither is. */
    @Transactional
    public PurchaseOrder place(String product, int quantity) {
        PurchaseOrder order = orders.save(new PurchaseOrder(product, quantity));
        OrderPlaced event = new OrderPlaced(UUID.randomUUID(), order.getId(), product, quantity);
        // Keyed by product, so one partition (and one consumer) owns each product's total.
        outbox.save(new OutboxEvent(product, toJson(event)));
        return order;
    }

    private String toJson(OrderPlaced event) {
        try {
            return json.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize " + event, e);
        }
    }
}

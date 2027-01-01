package com.sarthak.orders;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProductSalesListener {

    private final ProcessedEventRepository processed;
    private final ProductSalesRepository sales;
    private final ObjectMapper json;

    public ProductSalesListener(ProcessedEventRepository processed, ProductSalesRepository sales,
                                ObjectMapper json) {
        this.processed = processed;
        this.sales = sales;
        this.json = json;
    }

    @KafkaListener(topics = "${orders.topic}")
    @Transactional
    public void onOrderPlaced(String payload) throws JsonProcessingException {
        OrderPlaced event = json.readValue(payload, OrderPlaced.class);
        if (processed.existsById(event.eventId())) {
            return;
        }
        processed.save(new ProcessedEvent(event.eventId()));
        ProductSales total = sales.findById(event.product())
                .orElseGet(() -> new ProductSales(event.product()));
        total.add(event.quantity());
        sales.save(total);
    }
}

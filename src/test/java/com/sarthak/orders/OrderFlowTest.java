package com.sarthak.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 3, topics = "orders.placed",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderFlowTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ProductSalesRepository sales;
    @Autowired
    OutboxRepository outbox;
    @Autowired
    ProductSalesListener listener;
    @Autowired
    ObjectMapper json;

    @Test
    void placedOrdersReachTheSalesTotalThroughKafka() throws Exception {
        placeOrder("keyboard", 2);
        placeOrder("keyboard", 3);

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(unitsSold("keyboard")).isEqualTo(5));
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(outbox.findTop50ByPublishedAtIsNullOrderById()).isEmpty());
    }

    @Test
    void redeliveredEventIsCountedOnce() throws Exception {
        String payload = json.writeValueAsString(
                new OrderPlaced(UUID.randomUUID(), UUID.randomUUID(), "mouse", 4));

        listener.onOrderPlaced(payload);
        listener.onOrderPlaced(payload);

        assertThat(unitsSold("mouse")).isEqualTo(4);
    }

    @Test
    void invalidOrderIsRejected() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content("{\"product\":\"\",\"quantity\":0}")).andExpect(status().isBadRequest());
    }

    private void placeOrder(String product, int quantity) throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(new OrderController.PlaceOrderRequest(product, quantity))))
                .andExpect(status().isCreated());
    }

    private long unitsSold(String product) {
        return sales.findById(product).map(ProductSales::getUnitsSold).orElse(0L);
    }
}

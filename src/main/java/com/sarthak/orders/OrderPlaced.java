package com.sarthak.orders;

import java.util.UUID;

public record OrderPlaced(UUID eventId, UUID orderId, String product, int quantity) {
}

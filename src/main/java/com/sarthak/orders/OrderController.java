package com.sarthak.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class OrderController {

    public record PlaceOrderRequest(@NotBlank @Size(max = 100) String product, @Positive int quantity) {
    }

    private final OrderService service;
    private final PurchaseOrderRepository orders;
    private final ProductSalesRepository sales;

    public OrderController(OrderService service, PurchaseOrderRepository orders,
                           ProductSalesRepository sales) {
        this.service = service;
        this.orders = orders;
        this.sales = sales;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder place(@Valid @RequestBody PlaceOrderRequest request) {
        return service.place(request.product(), request.quantity());
    }

    @GetMapping("/orders/{id}")
    public PurchaseOrder order(@PathVariable("id") UUID id) {
        return orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/sales/{product}")
    public ProductSales sales(@PathVariable("product") String product) {
        return sales.findById(product).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

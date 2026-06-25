package com.refurb.ecommerce.order.controller;

import com.refurb.ecommerce.order.dto.OrderDtos.*;
import com.refurb.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@RequestHeader("X-User-Id") String userId, @RequestBody CheckoutRequest request) {
        return orderService.checkout(userId, request);
    }

    @GetMapping
    public List<OrderResponse> mine(@RequestHeader("X-User-Id") String userId) {
        return orderService.listMine(userId);
    }

    @PostMapping("/payments/verify")
    public OrderResponse verify(@Valid @RequestBody VerifyPaymentRequest request) {
        return orderService.verifyPayment(request);
    }
}


package com.refurb.ecommerce.order.service;

import com.refurb.ecommerce.order.client.CartClient;
import com.refurb.ecommerce.order.client.PaymentClient;
import com.refurb.ecommerce.order.domain.*;
import com.refurb.ecommerce.order.dto.OrderDtos.*;
import com.refurb.ecommerce.order.event.PaymentEvent;
import com.refurb.ecommerce.order.event.PaymentEventPublisher;
import com.refurb.ecommerce.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;
    private final PaymentEventPublisher eventPublisher;

    public OrderService(OrderRepository orders, CartClient cartClient, PaymentClient paymentClient,
                        PaymentEventPublisher eventPublisher) {
        this.orders = orders;
        this.cartClient = cartClient;
        this.paymentClient = paymentClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public OrderResponse checkout(String userId, CheckoutRequest request) {
        CartResponse cart = cartClient.getCart(userId);
        if (cart == null || cart.items() == null || cart.items().isEmpty()) {
            throw new IllegalArgumentException("cart is empty");
        }

        OrderEntity order = new OrderEntity();
        order.setUserId(userId);
        order.setUserEmail(request.email());
        order.setShippingAddress(request.shippingAddress());
        order.setTotalAmount(total(cart.items()));
        cart.items().forEach(item -> order.addItem(new OrderItemEntity(
                item.productId(), item.title(), item.quantity(), item.unitPrice())));
        OrderEntity saved = orders.save(order);

        cartClient.clearCart(userId);
        try {
            PaymentOrderResponse payment = paymentClient.createOrder(userId, toPaise(saved.getTotalAmount()), saved.getId().toString());
            saved.setRazorpayOrderId(payment.razorpayOrderId());
            return toResponse(saved);
        } catch (RuntimeException ex) {
            saved.setStatus(OrderStatus.PAYMENT_INIT_FAILED);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listMine(String userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public OrderResponse verifyPayment(VerifyPaymentRequest request) {
        var payment = paymentClient.verify(request);
        OrderEntity order = orders.findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new IllegalArgumentException("order not found"));
        order.setStatus(OrderStatus.PAID);
        order.setRazorpayPaymentId(payment.getRazorpayPaymentId().isBlank()
                ? request.razorpayPaymentId()
                : payment.getRazorpayPaymentId());
        eventPublisher.publish(new PaymentEvent(
                "PAYMENT_VERIFIED",
                order.getId(),
                order.getUserId(),
                order.getUserEmail(),
                order.getRazorpayOrderId(),
                order.getRazorpayPaymentId(),
                order.getTotalAmount(),
                order.getCurrency(),
                Instant.now()));
        return toResponse(order);
    }

    private BigDecimal total(List<CartItem> items) {
        return items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long toPaise(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getUserEmail(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getRazorpayOrderId(),
                order.getRazorpayPaymentId(),
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(item.getProductId(), item.getTitle(), item.getQuantity(), item.getUnitPrice()))
                        .toList(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }
}

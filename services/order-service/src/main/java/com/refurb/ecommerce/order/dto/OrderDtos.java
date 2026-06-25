package com.refurb.ecommerce.order.dto;

import com.refurb.ecommerce.order.domain.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class OrderDtos {
    private OrderDtos() {}

    public record CheckoutRequest(String email, String shippingAddress) {}

    public record VerifyPaymentRequest(@NotBlank String razorpayOrderId,
                                       @NotBlank String razorpayPaymentId,
                                       @NotBlank String razorpaySignature) {}

    public record CartResponse(String userId, List<CartItem> items, Instant updatedAt) {}

    public record CartItem(String productId, String title, int quantity, BigDecimal unitPrice) {}

    public record PaymentOrderResponse(String orderId, String razorpayOrderId, long amount, String currency, String keyId) {}

    public record OrderItemResponse(String productId, String title, int quantity, BigDecimal unitPrice) {}

    public record OrderResponse(UUID id, String userId, String userEmail, OrderStatus status, BigDecimal totalAmount,
                                String currency, String razorpayOrderId, String razorpayPaymentId,
                                List<OrderItemResponse> items, Instant createdAt, Instant updatedAt) {}
}


package com.refurb.ecommerce.order.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentEvent(String eventType, UUID orderId, String userId, String userEmail,
                           String razorpayOrderId, String razorpayPaymentId, BigDecimal amount,
                           String currency, Instant occurredAt) {
}


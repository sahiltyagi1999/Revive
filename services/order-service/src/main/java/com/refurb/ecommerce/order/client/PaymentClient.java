package com.refurb.ecommerce.order.client;

import com.refurb.ecommerce.order.dto.OrderDtos.PaymentOrderResponse;
import com.refurb.ecommerce.order.dto.OrderDtos.VerifyPaymentRequest;
import com.refurb.ecommerce.payment.grpc.CreatePaymentOrderRequest;
import com.refurb.ecommerce.payment.grpc.PaymentGrpcServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class PaymentClient {
    @GrpcClient("payment-service")
    private PaymentGrpcServiceGrpc.PaymentGrpcServiceBlockingStub paymentStub;

    public PaymentOrderResponse createOrder(String userId, long amountPaise, String orderId) {
        var data = paymentStub.createPaymentOrder(CreatePaymentOrderRequest.newBuilder()
                .setUserId(userId)
                .setAmount(amountPaise)
                .setCurrency("INR")
                .setIdempotencyKey(orderId)
                .build());

        return new PaymentOrderResponse(
                data.getOrderId(),
                data.getRazorpayOrderId(),
                data.getAmount(),
                data.getCurrency(),
                data.getKeyId());
    }

    public com.refurb.ecommerce.payment.grpc.VerifyPaymentResponse verify(VerifyPaymentRequest request) {
        return paymentStub.verifyPayment(com.refurb.ecommerce.payment.grpc.VerifyPaymentRequest.newBuilder()
                .setRazorpayOrderId(request.razorpayOrderId())
                .setRazorpayPaymentId(request.razorpayPaymentId())
                .setRazorpaySignature(request.razorpaySignature())
                .build());
    }
}

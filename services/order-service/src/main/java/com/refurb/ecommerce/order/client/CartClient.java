package com.refurb.ecommerce.order.client;

import com.refurb.ecommerce.cart.grpc.CartGrpcServiceGrpc;
import com.refurb.ecommerce.cart.grpc.ClearCartRequest;
import com.refurb.ecommerce.cart.grpc.GetCartRequest;
import com.refurb.ecommerce.order.dto.OrderDtos.CartResponse;
import com.refurb.ecommerce.order.dto.OrderDtos.CartItem;
import java.math.BigDecimal;
import java.time.Instant;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class CartClient {
    @GrpcClient("cart-service")
    private CartGrpcServiceGrpc.CartGrpcServiceBlockingStub cartStub;

    public CartResponse getCart(String userId) {
        com.refurb.ecommerce.cart.grpc.CartResponse response = cartStub.getCart(
                GetCartRequest.newBuilder().setUserId(userId).build());

        return new CartResponse(
                response.getUserId(),
                response.getItemsList().stream()
                        .map(item -> new CartItem(
                                item.getProductId(),
                                item.getTitle(),
                                item.getQuantity(),
                                new BigDecimal(item.getUnitPrice())))
                        .toList(),
                response.getUpdatedAt().isBlank() ? Instant.now() : Instant.parse(response.getUpdatedAt()));
    }

    public void clearCart(String userId) {
        cartStub.clearCart(ClearCartRequest.newBuilder().setUserId(userId).build());
    }
}

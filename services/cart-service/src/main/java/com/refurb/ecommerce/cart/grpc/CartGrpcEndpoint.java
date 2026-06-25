package com.refurb.ecommerce.cart.grpc;

import com.refurb.ecommerce.cart.service.CartService;
import io.grpc.stub.StreamObserver;
import java.math.BigDecimal;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class CartGrpcEndpoint extends CartGrpcServiceGrpc.CartGrpcServiceImplBase {
    private final CartService cartService;

    public CartGrpcEndpoint(CartService cartService) {
        this.cartService = cartService;
    }

    @Override
    public void getCart(GetCartRequest request, StreamObserver<CartResponse> responseObserver) {
        var cart = cartService.get(request.getUserId());
        CartResponse.Builder response = CartResponse.newBuilder()
                .setUserId(cart.userId())
                .setUpdatedAt(cart.updatedAt().toString());

        cart.items().forEach(item -> response.addItems(CartItem.newBuilder()
                .setProductId(item.productId())
                .setTitle(item.title())
                .setQuantity(item.quantity())
                .setUnitPrice(item.unitPrice() == null ? BigDecimal.ZERO.toPlainString() : item.unitPrice().toPlainString())
                .build()));

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    @Override
    public void clearCart(ClearCartRequest request, StreamObserver<ClearCartResponse> responseObserver) {
        cartService.clear(request.getUserId());
        responseObserver.onNext(ClearCartResponse.newBuilder().setCleared(true).build());
        responseObserver.onCompleted();
    }
}


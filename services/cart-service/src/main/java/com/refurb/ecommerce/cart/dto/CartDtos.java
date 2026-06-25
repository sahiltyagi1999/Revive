package com.refurb.ecommerce.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class CartDtos {
    private CartDtos() {}

    public record AddCartItemRequest(@NotBlank String productId, @NotBlank String title,
                                     @Min(1) int quantity, BigDecimal unitPrice) {}

    public record UpdateQuantityRequest(@Min(0) int quantity) {}

    public record CartItem(String productId, String title, int quantity, BigDecimal unitPrice) {}

    public record CartResponse(String userId, List<CartItem> items, Instant updatedAt) {
        public static CartResponse empty(String userId) {
            return new CartResponse(userId, new ArrayList<>(), Instant.now());
        }
    }
}


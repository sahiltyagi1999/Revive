package com.refurb.ecommerce.cart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.refurb.ecommerce.cart.dto.CartDtos.*;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    private static final Duration CART_TTL = Duration.ofDays(7);
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public CartService(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    // Repository pattern: Redis access is hidden behind this service so controllers do not depend on storage details.
    public CartResponse get(String userId) {
        String value = redis.opsForValue().get(key(userId));
        if (value == null) {
            return CartResponse.empty(userId);
        }
        try {
            return objectMapper.readValue(value, CartResponse.class);
        } catch (Exception ex) {
            throw new IllegalStateException("cart payload is corrupted");
        }
    }

    public CartResponse add(String userId, AddCartItemRequest request) {
        CartResponse cart = get(userId);
        var items = new ArrayList<>(cart.items());
        boolean merged = false;
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            if (item.productId().equals(request.productId())) {
                items.set(i, new CartItem(item.productId(), item.title(), item.quantity() + request.quantity(), item.unitPrice()));
                merged = true;
                break;
            }
        }
        if (!merged) {
            items.add(new CartItem(request.productId(), request.title(), request.quantity(), request.unitPrice()));
        }
        return save(new CartResponse(userId, items, Instant.now()));
    }

    public CartResponse update(String userId, String productId, int quantity) {
        CartResponse cart = get(userId);
        var items = cart.items().stream()
                .filter(item -> !item.productId().equals(productId) || quantity > 0)
                .map(item -> item.productId().equals(productId)
                        ? new CartItem(item.productId(), item.title(), quantity, item.unitPrice())
                        : item)
                .toList();
        return save(new CartResponse(userId, items, Instant.now()));
    }

    public void clear(String userId) {
        redis.delete(key(userId));
    }

    private CartResponse save(CartResponse cart) {
        try {
            redis.opsForValue().set(key(cart.userId()), objectMapper.writeValueAsString(cart), CART_TTL);
            return cart;
        } catch (Exception ex) {
            throw new IllegalStateException("failed to save cart");
        }
    }

    private String key(String userId) {
        return "cart:" + userId;
    }
}


package com.refurb.ecommerce.cart.controller;

import com.refurb.ecommerce.cart.dto.CartDtos.*;
import com.refurb.ecommerce.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get(@RequestHeader("X-User-Id") String userId) {
        return cartService.get(userId);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse add(@RequestHeader("X-User-Id") String userId, @Valid @RequestBody AddCartItemRequest request) {
        return cartService.add(userId, request);
    }

    @PatchMapping("/items/{productId}")
    public CartResponse update(@RequestHeader("X-User-Id") String userId,
                               @PathVariable String productId,
                               @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.update(userId, productId, request.quantity());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(@RequestHeader("X-User-Id") String userId) {
        cartService.clear(userId);
    }
}


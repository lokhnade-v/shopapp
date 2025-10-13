package com.yash.shopapp.controller;

import com.yash.shopapp.dto.CartItemRequest;
import com.yash.shopapp.dto.CartResponse;
import com.yash.shopapp.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Cart endpoints for authenticated users.
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartResponse> add(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CartItemRequest request) {
        CartResponse resp = cartService.addToCart(userDetails.getUsername(), request);
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<CartResponse> remove(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        CartResponse resp = cartService.removeFromCart(userDetails.getUsername(), id);
        return ResponseEntity.ok(resp);
    }

    @GetMapping
    public ResponseEntity<CartResponse> get(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.getCart(userDetails.getUsername()));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<CartResponse> clear(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.clearCart(userDetails.getUsername()));
    }
}

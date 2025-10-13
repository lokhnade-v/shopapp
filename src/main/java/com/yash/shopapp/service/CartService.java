package com.yash.shopapp.service;

import com.yash.shopapp.dto.CartItemRequest;
import com.yash.shopapp.dto.CartResponse;

public interface CartService {
    CartResponse addToCart(String userEmail, CartItemRequest request);
    CartResponse removeFromCart(String userEmail, Long cartItemId);
    CartResponse getCart(String userEmail);
    CartResponse clearCart(String userEmail);
}

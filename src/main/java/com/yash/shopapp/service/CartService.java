package com.yash.shopapp.service;

import com.yash.shopapp.dto.CartItemDTO;
import com.yash.shopapp.models.CartItem;

import java.util.List;

/**
 * Service interface for shopping cart operations.
 * Handles cart item management and cart operations.
 */
public interface CartService {

    List<CartItemDTO> getCartItems(Long userId);

    CartItem addToCart(Long userId, Long productId, Integer quantity);

    void updateCartItem(Long userId, Long productId, Integer quantity);

    void removeFromCart(Long userId, Long productId);

    void clearCart(Long userId);

    Double getCartTotal(Long userId);
}
package com.yash.shopapp.controller;

import com.yash.shopapp.dto.CartItemDTO;
import com.yash.shopapp.response.ApiResponse;
import com.yash.shopapp.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for shopping cart operations.
 * Handles cart item management for authenticated users.
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CartController {

    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    @Autowired
    private CartService cartService;

    /**
     * Get current user's cart items
     */
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CartItemDTO>>> getCartItems(@RequestHeader("userId") Long userId) {
        logger.info("Fetching cart items for user ID: {}", userId);
        List<CartItemDTO> cartItems = cartService.getCartItems(userId);
        return ResponseEntity.ok(ApiResponse.success(cartItems, "Cart items retrieved successfully"));
    }

    /**
     * Add item to cart
     */
    @PostMapping("/add")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> addToCart(
            @RequestHeader("userId") Long userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        logger.info("Adding product ID: {} to cart for user ID: {} with quantity: {}", productId, userId, quantity);
        cartService.addToCart(userId, productId, quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Item added to cart successfully"));
    }

    /**
     * Update cart item quantity
     */
    @PutMapping("/update")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateCartItem(
            @RequestHeader("userId") Long userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        logger.info("Updating cart item for user ID: {}, product ID: {} to quantity: {}", userId, productId, quantity);
        cartService.updateCartItem(userId, productId, quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Cart item updated successfully"));
    }

    /**
     * Remove item from cart
     */
    @DeleteMapping("/remove")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> removeFromCart(
            @RequestHeader("userId") Long userId,
            @RequestParam Long productId) {
        logger.info("Removing product ID: {} from cart for user ID: {}", productId, userId);
        cartService.removeFromCart(userId, productId);
        return ResponseEntity.ok(ApiResponse.success(null, "Item removed from cart successfully"));
    }

    /**
     * Clear entire cart
     */
    @DeleteMapping("/clear")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> clearCart(@RequestHeader("userId") Long userId) {
        logger.info("Clearing cart for user ID: {}", userId);
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Cart cleared successfully"));
    }

    /**
     * Get cart total
     */
    @GetMapping("/total")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Double>> getCartTotal(@RequestHeader("userId") Long userId) {
        logger.info("Calculating cart total for user ID: {}", userId);
        Double total = cartService.getCartTotal(userId);
        return ResponseEntity.ok(ApiResponse.success(total, "Cart total calculated successfully"));
    }
}
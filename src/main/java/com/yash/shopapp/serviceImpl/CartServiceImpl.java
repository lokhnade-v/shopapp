package com.yash.shopapp.service.impl;

import com.yash.shopapp.dto.CartItemDTO;
import com.yash.shopapp.exception.InsufficientInventoryException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.models.Cart;
import com.yash.shopapp.models.CartItem;
import com.yash.shopapp.models.Product;
import com.yash.shopapp.models.User;
import com.yash.shopapp.repository.CartItemRepository;
import com.yash.shopapp.repository.CartRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.service.CartService;
import com.yash.shopapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of CartService interface.
 * Provides business logic for shopping cart operations.
 */
@Service
@Transactional
public class CartServiceImpl implements CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<CartItemDTO> getCartItems(Long userId) {
        logger.debug("Fetching cart items for user ID: {}", userId);
        Cart cart = getOrCreateCart(userId);
        return cartItemRepository.findByCartIdWithProduct(cart.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CartItem addToCart(Long userId, Long productId, Integer quantity) {
        logger.info("Adding product ID: {} to cart for user ID: {} with quantity: {}", productId, userId, quantity);

        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Check inventory
        if (product.getInventory() < quantity) {
            throw new InsufficientInventoryException(product.getName(), quantity, product.getInventory());
        }

        // Check if item already exists in cart
        Optional<CartItem> existingCartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        CartItem cartItem;
        if (existingCartItem.isPresent()) {
            cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
        }

        CartItem savedCartItem = cartItemRepository.save(cartItem);
        logger.info("Product added to cart successfully");
        return savedCartItem;
    }

    @Override
    public void updateCartItem(Long userId, Long productId, Integer quantity) {
        logger.info("Updating cart item for user ID: {}, product ID: {} to quantity: {}", userId, productId, quantity);

        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", "product id", productId));

        Product product = cartItem.getProduct();
        if (product.getInventory() < quantity) {
            throw new InsufficientInventoryException(product.getName(), quantity, product.getInventory());
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            logger.info("Cart item removed due to zero quantity");
        } else {
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
            logger.info("Cart item updated successfully");
        }
    }

    @Override
    public void removeFromCart(Long userId, Long productId) {
        logger.info("Removing product ID: {} from cart for user ID: {}", productId, userId);

        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", "product id", productId));

        cartItemRepository.delete(cartItem);
        logger.info("Product removed from cart successfully");
    }

    @Override
    public void clearCart(Long userId) {
        logger.info("Clearing cart for user ID: {}", userId);
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
        logger.info("Cart cleared successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public Double getCartTotal(Long userId) {
        logger.debug("Calculating cart total for user ID: {}", userId);
        List<CartItemDTO> cartItems = getCartItems(userId);
        return cartItems.stream()
                .mapToDouble(item -> item.getTotalPrice().doubleValue())
                .sum();
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userService.getUserById(userId);
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    private CartItemDTO convertToDTO(CartItem cartItem) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setProductId(cartItem.getProduct().getId());
        dto.setProductName(cartItem.getProduct().getName());
        dto.setProductPrice(cartItem.getProduct().getPrice());
        dto.setQuantity(cartItem.getQuantity());
        dto.setTotalPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        return dto;
    }
}
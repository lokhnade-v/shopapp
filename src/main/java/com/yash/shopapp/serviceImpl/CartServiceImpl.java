package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.CartItemRequest;
import com.yash.shopapp.dto.CartResponse;
import com.yash.shopapp.entity.Cart;
import com.yash.shopapp.entity.CartItem;
import com.yash.shopapp.entity.Product;
import com.yash.shopapp.entity.User;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.repository.CartItemRepository;
import com.yash.shopapp.repository.CartRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Cart service implementation providing add/remove/list/clear operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    @Override
    @Transactional
    public CartResponse addToCart(String userEmail, CartItemRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = Cart.builder().user(user).createdAt(Instant.now()).build();
            return cartRepository.save(c);
        });

        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (product.getInventory() == null || product.getInventory() < request.getQuantity()) {
            throw new RuntimeException("Insufficient inventory");
        }

        CartItem item = CartItem.builder().cart(cart).product(product).quantity(request.getQuantity()).addedAt(Instant.now()).build();
        cart.getCartItems().add(item);
        cartRepository.save(cart);
        log.info("Added product {} to cart id={}", product.getId(), cart.getId());
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeFromCart(String userEmail, Long cartItemId) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        CartItem item = cartItemRepository.findById(cartItemId).orElseThrow(() -> new ResourceNotFoundException("CartItem not found"));
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to user cart");
        }
        cart.getCartItems().remove(item);
        cartItemRepository.delete(item);
        return toResponse(cart);
    }

    @Override
    public CartResponse getCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUser(user).orElseGet(() -> Cart.builder().user(user).createdAt(Instant.now()).build());
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse clearCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.getCartItems().clear();
        cartRepository.save(cart);
        return toResponse(cart);
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse resp = CartResponse.builder()
                .id(cart.getId())
                .userEmail(cart.getUser().getEmail())
                .createdAt(cart.getCreatedAt())
                .items(cart.getCartItems().stream().map(ci -> CartResponse.CartItemDto.builder()
                        .id(ci.getId())
                        .productId(ci.getProduct().getId())
                        .productName(ci.getProduct().getName())
                        .quantity(ci.getQuantity())
                        .imageFileName(ci.getProduct().getImages()!=null && !ci.getProduct().getImages().isEmpty() ? ci.getProduct().getImages().get(0).getFileName() : null)
                        .build()).collect(Collectors.toList()))
                .build();
        return resp;
    }
}

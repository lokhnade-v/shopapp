package com.yash.shopapp.service;

import com.yash.shopapp.repository.CartRepository;
import com.yash.shopapp.repository.CartItemRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.serviceImpl.CartServiceImpl;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * Basic unit test skeleton for CartService.
 */
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CartItemRepository cartItemRepository;

    private CartServiceImpl cartService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        cartService = new CartServiceImpl(cartRepository, userRepository, productRepository, cartItemRepository);
    }

    @Test
    public void testGetCart_callsUserLookup() {
        try {
            cartService.getCart("nonexistent@example.com");
        } catch (Exception ignored) {}
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }
}
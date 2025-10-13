package com.yash.shopapp.service;

import com.yash.shopapp.repository.OrderRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.serviceImpl.OrderServiceImpl;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * Basic unit test skeleton for OrderService.
 */
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    private OrderServiceImpl orderService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderServiceImpl(null, userRepository, orderRepository, null, productRepository);
    }

    @Test
    public void testGetAllOrders_callsRepo() {
        orderService.getAllOrders();
        verify(orderRepository, times(1)).findAll();
    }
}
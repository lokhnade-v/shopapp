package com.yash.shopapp.service;

import com.yash.shopapp.dto.OrderDTO;
import com.yash.shopapp.enums.OrderStatus;

import java.util.List;

/**
 * Service interface for order management operations.
 * Handles order placement, tracking, and status updates.
 */
public interface OrderService {

    OrderDTO placeOrder(Long userId);

    List<OrderDTO> getUserOrders(Long userId);

    OrderDTO getOrderById(Long userId, Long orderId);

    OrderDTO cancelOrder(Long userId, Long orderId);

    List<OrderDTO> getAllOrders();

    OrderDTO updateOrderStatus(Long orderId, OrderStatus status);

    List<OrderDTO> getOrdersByStatus(OrderStatus status);
}

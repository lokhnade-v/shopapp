package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.OrderDTO;
import com.yash.shopapp.dto.OrderItemDTO;
import com.yash.shopapp.enums.OrderStatus;
import com.yash.shopapp.exception.InsufficientInventoryException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.models.*;
import com.yash.shopapp.repository.OrderRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.service.CartService;
import com.yash.shopapp.service.OrderService;
import com.yash.shopapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of OrderService interface.
 * Provides business logic for order management operations.
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public OrderDTO placeOrder(Long userId) {
        logger.info("Placing order for user ID: {}", userId);

        // Get user cart items
        List<com.yash.shopapp.dto.CartItemDTO> cartItems = cartService.getCartItems(userId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cannot place order with empty cart");
        }

        // Validate inventory and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (com.yash.shopapp.dto.CartItemDTO cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", cartItem.getProductId()));

            if (product.getInventory() < cartItem.getQuantity()) {
                throw new InsufficientInventoryException(product.getName(), cartItem.getQuantity(), product.getInventory());
            }

            BigDecimal itemTotal = cartItem.getProductPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        // Create order
        User user = userService.getUserById(userId);
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING);

        // Create order items and update inventory
        for (com.yash.shopapp.dto.CartItemDTO cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", cartItem.getProductId()));

            // Update inventory
            product.setInventory(product.getInventory() - cartItem.getQuantity());
            productRepository.save(product);

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProductPrice());
            orderItem.setTotalPrice(cartItem.getTotalPrice());

            order.getOrderItems().add(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        // Clear cart after successful order
        cartService.clearCart(userId);

        logger.info("Order placed successfully with ID: {}", savedOrder.getId());
        return convertToDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders(Long userId) {
        logger.debug("Fetching orders for user ID: {}", userId);
        return orderRepository.findByUserIdWithItems(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long userId, Long orderId) {
        logger.debug("Fetching order with ID: {} for user ID: {}", orderId, userId);
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Check if order belongs to user (unless admin)
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }

        return convertToDTO(order);
    }

    @Override
    public OrderDTO cancelOrder(Long userId, Long orderId) {
        logger.info("Cancelling order with ID: {} for user ID: {}", orderId, userId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Check if order belongs to user
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }

        // Check if order can be cancelled
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel order that has already been shipped or delivered");
        }

        // Restore inventory
        for (OrderItem orderItem : order.getOrderItems()) {
            Product product = orderItem.getProduct();
            product.setInventory(product.getInventory() + orderItem.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);

        logger.info("Order cancelled successfully with ID: {}", orderId);
        return convertToDTO(updatedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        logger.debug("Fetching all orders");
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus status) {
        logger.info("Updating order status to {} for order ID: {}", status, orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        logger.info("Order status updated successfully for order ID: {}", orderId);
        return convertToDTO(updatedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(OrderStatus status) {
        logger.debug("Fetching orders with status: {}", status);
        return orderRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convert Order entity to OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        if (order == null) {
            return null;
        }

        List<OrderItemDTO> orderItems = order.getOrderItems().stream()
                .map(this::convertOrderItemToDTO)
                .collect(Collectors.toList());

        // Create OrderDTO with all fields
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setId(order.getId());
        orderDTO.setUserId(order.getUser().getId());
        orderDTO.setUserEmail(order.getUser().getEmail());
        orderDTO.setUserName(order.getUser().getFirstName() + " " + order.getUser().getLastName());
        orderDTO.setTotalAmount(order.getTotalAmount());
        orderDTO.setStatus(order.getStatus());
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setOrderItems(orderItems);

        return orderDTO;
    }

    /**
     * Convert OrderItem entity to OrderItemDTO
     */
    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }

        OrderItemDTO dto = new OrderItemDTO();
        dto.setProductId(orderItem.getProduct().getId());
        dto.setProductName(orderItem.getProduct().getName());
        dto.setQuantity(orderItem.getQuantity());
        dto.setUnitPrice(orderItem.getUnitPrice());
        dto.setTotalPrice(orderItem.getTotalPrice());

        return dto;
    }
}
package com.yash.shopapp.response;

import com.yash.shopapp.dto.OrderItemDTO;
import com.yash.shopapp.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response object for order details.
 * Extends OrderDTO with additional fields if needed.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime orderDate;
    private List<OrderItemDTO> orderItems;

    // Additional admin-specific fields if needed
    private String shippingAddress;
    private String contactNumber;
}
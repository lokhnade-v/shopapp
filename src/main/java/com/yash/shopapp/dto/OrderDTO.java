package com.yash.shopapp.dto;

import com.yash.shopapp.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for Order entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime orderDate;
    private List<OrderItemDTO> orderItems;

    // Constructor without additional fields for backward compatibility
    public OrderDTO(Long id, Long userId, String userEmail, BigDecimal totalAmount,
                    OrderStatus status, LocalDateTime orderDate, List<OrderItemDTO> orderItems) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
        this.orderItems = orderItems;
        this.userName = userEmail.split("@")[0]; // Default username
    }
}
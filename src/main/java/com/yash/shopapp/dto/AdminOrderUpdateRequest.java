package com.yash.shopapp.dto;

import com.yash.shopapp.enumm.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import lombok.*;

/**
 * Admin request to update an order (modification requires approval).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminOrderUpdateRequest {
    private OrderStatus newStatus;
    private String adminNote;
}

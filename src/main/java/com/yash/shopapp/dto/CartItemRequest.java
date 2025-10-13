package com.yash.shopapp.dto;

import lombok.*;

/**
 * Request to add or update cart items.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemRequest {
    private Long productId;
    private Integer quantity;
}

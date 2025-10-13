package com.yash.shopapp.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

/**
 * Cart response DTO.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponse {
    private Long id;
    private String userEmail;
    private Instant createdAt;
    private List<CartItemDto> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CartItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private String imageFileName;
    }
}

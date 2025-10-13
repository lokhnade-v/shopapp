package com.yash.shopapp.dto;

import lombok.*;

/**
 * Category DTO.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {
    private Long id;
    private String name;
    private String description;
}

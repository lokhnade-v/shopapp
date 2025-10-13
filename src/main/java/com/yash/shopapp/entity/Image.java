package com.yash.shopapp.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Stores image metadata. Actual file stored on filesystem.
 */
@Entity
@Table(name = "image")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Image {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String fileType;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}

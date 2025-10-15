package com.yash.shopapp.service;

import com.yash.shopapp.dto.ProductDTO;
import com.yash.shopapp.models.Product;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service interface for product management operations.
 * Handles product CRUD operations and image management.
 */
public interface ProductService {

    ProductDTO createProduct(ProductDTO productDTO, List<MultipartFile> images);

    ProductDTO getProductById(Long productId);

    List<ProductDTO> getAllProducts();

    List<ProductDTO> getProductsByCategory(Long categoryId);

    List<ProductDTO> searchProducts(String keyword);

    ProductDTO updateProduct(Long productId, ProductDTO productDTO);

    void deleteProduct(Long productId);

    void addProductImages(Long productId, List<MultipartFile> images);

    void removeProductImage(Long productId, Long imageId);

    byte[] getProductImage(Long imageId);
}
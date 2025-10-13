package com.yash.shopapp.service;

import com.yash.shopapp.dto.ProductDto;
import com.yash.shopapp.dto.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductDto dto, List<MultipartFile> images);
    List<ProductResponse> getAllProducts();
    ProductResponse getProductById(Long id);
    ProductResponse updateProduct(Long id, ProductDto dto);
    void deleteProduct(Long id);
}

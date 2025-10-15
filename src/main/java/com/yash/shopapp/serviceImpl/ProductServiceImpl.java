package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.ProductDTO;
import com.yash.shopapp.exception.ResourceAlreadyExistsException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.models.Category;
import com.yash.shopapp.models.Image;
import com.yash.shopapp.models.Product;
import com.yash.shopapp.repository.CategoryRepository;
import com.yash.shopapp.repository.ImageRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ProductService interface.
 * Provides business logic for product management operations.
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Override
    public ProductDTO createProduct(ProductDTO productDTO, List<MultipartFile> images) {
        logger.info("Creating new product: {}", productDTO.getName());

        // Check if product already exists
        if (productRepository.existsByName(productDTO.getName())) {
            logger.warn("Product creation failed: Product with name {} already exists", productDTO.getName());
            throw new ResourceAlreadyExistsException("Product", "name", productDTO.getName());
        }

        // Get category
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDTO.getCategoryId()));

        // Create product
        com.yash.shopapp.models.Product product = new Product();
        product.setName(productDTO.getName());
        product.setBrand(productDTO.getBrand());
        product.setPrice(productDTO.getPrice());
        product.setInventory(productDTO.getInventory());
        product.setDescription(productDTO.getDescription());
        product.setCategory(category);

        // Save product first to get ID
        Product savedProduct = productRepository.save(product);

        // Save images if provided
        if (images != null && !images.isEmpty()) {
            saveProductImages(savedProduct, images);
        }

        ProductDTO savedProductDTO = convertToDTO(savedProduct);
        logger.info("Product created successfully with ID: {}", savedProduct.getId());
        return savedProductDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long productId) {
        logger.debug("Fetching product with ID: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return convertToDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        logger.debug("Fetching all products");
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        logger.debug("Fetching products for category ID: {}", categoryId);
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String keyword) {
        logger.debug("Searching products with keyword: {}", keyword);
        return productRepository.findByNameContaining(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        logger.info("Updating product with ID: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Check if name is being changed and if new name already exists
        if (!product.getName().equals(productDTO.getName()) &&
                productRepository.existsByName(productDTO.getName())) {
            throw new ResourceAlreadyExistsException("Product", "name", productDTO.getName());
        }

        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDTO.getCategoryId()));

        product.setName(productDTO.getName());
        product.setBrand(productDTO.getBrand());
        product.setPrice(productDTO.getPrice());
        product.setInventory(productDTO.getInventory());
        product.setDescription(productDTO.getDescription());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);
        logger.info("Product updated successfully with ID: {}", productId);
        return convertToDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long productId) {
        logger.info("Deleting product with ID: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Delete associated images first
        imageRepository.deleteByProductId(productId);
        productRepository.delete(product);
        logger.info("Product deleted successfully with ID: {}", productId);
    }

    @Override
    public void addProductImages(Long productId, List<MultipartFile> images) {
        logger.info("Adding images to product with ID: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        saveProductImages(product, images);
        logger.info("Added {} images to product with ID: {}", images.size(), productId);
    }

    @Override
    public void removeProductImage(Long productId, Long imageId) {
        logger.info("Removing image with ID: {} from product with ID: {}", imageId, productId);
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image", "id", imageId));

        if (!image.getProduct().getId().equals(productId)) {
            throw new ResourceNotFoundException("Image", "id", imageId);
        }

        imageRepository.delete(image);
        logger.info("Image removed successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getProductImage(Long imageId) {
        logger.debug("Fetching image with ID: {}", imageId);
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image", "id", imageId));
        return image.getImageData();
    }

    private void saveProductImages(Product product, List<MultipartFile> images) {
        for (MultipartFile file : images) {
            if (!file.isEmpty()) {
                try {
                    Image image = new Image();
                    image.setFileName(file.getOriginalFilename());
                    image.setFileType(file.getContentType());
                    image.setImageData(file.getBytes());
                    image.setProduct(product);
                    imageRepository.save(image);
                } catch (IOException e) {
                    logger.error("Error saving image: {}", file.getOriginalFilename(), e);
                    throw new RuntimeException("Failed to save image: " + file.getOriginalFilename(), e);
                }
            }
        }
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setBrand(product.getBrand());
        dto.setPrice(product.getPrice());
        dto.setInventory(product.getInventory());
        dto.setDescription(product.getDescription());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        return dto;
    }
}
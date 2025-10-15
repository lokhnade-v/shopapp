package com.yash.shopapp.controller;

import com.yash.shopapp.dto.CategoryDTO;
import com.yash.shopapp.dto.OrderDTO;
import com.yash.shopapp.dto.ProductDTO;
import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.enums.OrderStatus;
import com.yash.shopapp.response.ApiResponse;
import com.yash.shopapp.service.CategoryService;
import com.yash.shopapp.service.OrderService;
import com.yash.shopapp.service.ProductService;
import com.yash.shopapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST controller for admin-specific operations.
 * Handles administrative tasks like user management, order management, etc.
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private OrderService orderService;

    // ========== USER MANAGEMENT ==========

    /**
     * Get all users
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        logger.info("Fetching all users (Admin)");
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long userId) {
        logger.info("Fetching user with ID: {} (Admin)", userId);
        UserDTO user = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    /**
     * Delete user
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        logger.info("Deleting user with ID: {} (Admin)", userId);
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }

    // ========== PRODUCT MANAGEMENT ==========

    /**
     * Create new product
     */
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(
            @Valid @RequestBody ProductDTO productDTO) {
        logger.info("Creating new product: {}", productDTO.getName());
        ProductDTO createdProduct = productService.createProduct(productDTO, null);
        return ResponseEntity.ok(ApiResponse.success(createdProduct, "Product created successfully"));
    }

    /**
     * Create product with images
     */
    @PostMapping(value = "/products/with-images", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<ProductDTO>> createProductWithImages(
            @RequestPart @Valid ProductDTO productDTO,
            @RequestPart(required = false) List<MultipartFile> images) {
        logger.info("Creating new product with images: {}", productDTO.getName());
        ProductDTO createdProduct = productService.createProduct(productDTO, images);
        return ResponseEntity.ok(ApiResponse.success(createdProduct, "Product created successfully"));
    }

    /**
     * Update product
     */
    @PutMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDTO productDTO) {
        logger.info("Updating product with ID: {}", productId);
        ProductDTO updatedProduct = productService.updateProduct(productId, productDTO);
        return ResponseEntity.ok(ApiResponse.success(updatedProduct, "Product updated successfully"));
    }

    /**
     * Delete product
     */
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long productId) {
        logger.info("Deleting product with ID: {}", productId);
        productService.deleteProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted successfully"));
    }

    /**
     * Add images to product
     */
    @PostMapping(value = "/products/{productId}/images", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<Void>> addProductImages(
            @PathVariable Long productId,
            @RequestPart List<MultipartFile> images) {
        logger.info("Adding {} images to product with ID: {}", images.size(), productId);
        productService.addProductImages(productId, images);
        return ResponseEntity.ok(ApiResponse.success(null, "Images added successfully"));
    }

    // ========== CATEGORY MANAGEMENT ==========

    /**
     * Create new category
     */
    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<CategoryDTO>> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        logger.info("Creating new category: {}", categoryDTO.getName());
        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
        return ResponseEntity.ok(ApiResponse.success(createdCategory, "Category created successfully"));
    }

    /**
     * Update category
     */
    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<CategoryDTO>> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        logger.info("Updating category with ID: {}", categoryId);
        CategoryDTO updatedCategory = categoryService.updateCategory(categoryId, categoryDTO);
        return ResponseEntity.ok(ApiResponse.success(updatedCategory, "Category updated successfully"));
    }

    /**
     * Delete category
     */
    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long categoryId) {
        logger.info("Deleting category with ID: {}", categoryId);
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(null, "Category deleted successfully"));
    }

    // ========== ORDER MANAGEMENT ==========

    /**
     * Get all orders
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getAllOrders() {
        logger.info("Fetching all orders (Admin)");
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.success(orders, "All orders retrieved successfully"));
    }

    /**
     * Get order by ID
     */
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderById(@PathVariable Long orderId) {
        logger.info("Fetching order with ID: {} (Admin)", orderId);
        // For admin, we can get order directly without user validation
        OrderDTO order = orderService.getAllOrders()
                .stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        return ResponseEntity.ok(ApiResponse.success(order, "Order retrieved successfully"));
    }

    /**
     * Update order status
     */
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderDTO>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        logger.info("Updating order status to {} for order ID: {}", status, orderId);
        OrderDTO order = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(ApiResponse.success(order, "Order status updated successfully"));
    }

    /**
     * Get orders by status
     */
    @GetMapping("/orders/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getOrdersByStatus(@PathVariable OrderStatus status) {
        logger.info("Fetching orders with status: {}", status);
        List<OrderDTO> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved successfully"));
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse<Object>> getDashboardStats() {
        logger.info("Fetching dashboard statistics");

        var stats = new Object() {
            public final long totalUsers = userService.getAllUsers().size();
            public final long totalProducts = productService.getAllProducts().size();
            public final long totalOrders = orderService.getAllOrders().size();
            public final double revenue = orderService.getAllOrders().stream()
                    .mapToDouble(order -> order.getTotalAmount().doubleValue())
                    .sum();
        };

        return ResponseEntity.ok(ApiResponse.success(stats, "Dashboard statistics retrieved successfully"));
    }
}
package com.yash.shopapp.service;

import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.serviceImpl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * Basic unit test skeleton for ProductService.
 */
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        productService = new ProductServiceImpl(productRepository, null, new ModelMapper());
    }

    @Test
    public void testGetAllProducts_callsRepository() {
        productService.getAllProducts();
        verify(productRepository, times(1)).findAll();
    }
}

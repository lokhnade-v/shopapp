package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.ProductDto;
import com.yash.shopapp.dto.ProductResponse;
import com.yash.shopapp.entity.Image;
import com.yash.shopapp.entity.Product;
import com.yash.shopapp.exception.ResourceAlreadyExistsException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.repository.ImageRepository;
import com.yash.shopapp.repository.ProductRepository;
import com.yash.shopapp.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Product service implementation.
 */
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ImageRepository imageRepository;
    private final ModelMapper modelMapper;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public ProductServiceImpl(ProductRepository productRepository, ImageRepository imageRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public com.yash.shopapp.dto.ProductResponse createProduct(ProductDto dto, List<MultipartFile> images) {
        productRepository.findByName(dto.getName()).ifPresent(p -> { throw new ResourceAlreadyExistsException("Product already exists"); });

        Product product = Product.builder()
                .name(dto.getName())
                .brand(dto.getBrand())
                .price(dto.getPrice())
                .inventory(dto.getInventory())
                .description(dto.getDescription())
                .build();

        Product saved = productRepository.save(product);

        if (images != null) {
            Path dir = Paths.get(uploadDir);
            try { Files.createDirectories(dir); } catch (IOException e) { throw new RuntimeException(e); }

            for (MultipartFile file : images) {
                String filename = Instant.now().toEpochMilli() + "_" + file.getOriginalFilename();
                Path target = dir.resolve(filename);
                try {
                    file.transferTo(target.toFile());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to save file", e);
                }
                Image img = Image.builder().fileName(filename).fileType(file.getContentType()).product(saved).build();
                imageRepository.save(img);
                saved.getImages().add(img);
            }
            productRepository.save(saved);
        }

        ProductResponse resp = modelMapper.map(saved, ProductResponse.class);
        if (saved.getImages() != null) {
            resp.setImageFileNames(saved.getImages().stream().map(Image::getFileName).collect(Collectors.toList()));
        }
        return resp;
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(p -> {
            ProductResponse resp = modelMapper.map(p, ProductResponse.class);
            if (p.getImages()!=null) resp.setImageFileNames(p.getImages().stream().map(Image::getFileName).collect(Collectors.toList()));
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        ProductResponse resp = modelMapper.map(p, ProductResponse.class);
        if (p.getImages()!=null) resp.setImageFileNames(p.getImages().stream().map(Image::getFileName).collect(Collectors.toList()));
        return resp;
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductDto dto) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        p.setName(dto.getName());
        p.setBrand(dto.getBrand());
        p.setPrice(dto.getPrice());
        p.setInventory(dto.getInventory());
        p.setDescription(dto.getDescription());
        Product saved = productRepository.save(p);
        ProductResponse resp = modelMapper.map(saved, ProductResponse.class);
        if (saved.getImages()!=null) resp.setImageFileNames(saved.getImages().stream().map(Image::getFileName).collect(Collectors.toList()));
        return resp;
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product p = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        // delete images from FS
        if (p.getImages() != null) {
            for (Image img : p.getImages()) {
                Path target = Paths.get(uploadDir).resolve(img.getFileName());
                try { Files.deleteIfExists(target); } catch (IOException ignored) {}
            }
        }
        productRepository.delete(p);
    }
}

package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.CategoryDto;
import com.yash.shopapp.entity.Category;
import com.yash.shopapp.exception.ResourceAlreadyExistsException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.repository.CategoryRepository;
import com.yash.shopapp.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Category service implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryDto dto) {
        categoryRepository.findByName(dto.getName()).ifPresent(c -> { throw new ResourceAlreadyExistsException("Category already exists"); });
        Category cat = Category.builder().name(dto.getName()).description(dto.getDescription()).build();
        Category saved = categoryRepository.save(cat);
        log.info("Created category id={}", saved.getId());
        return modelMapper.map(saved, CategoryDto.class);
    }

    @Override
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto dto) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        Category saved = categoryRepository.save(c);
        log.info("Updated category id={}", saved.getId());
        return modelMapper.map(saved, CategoryDto.class);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(c);
        log.info("Deleted category id={}", id);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream().map(c -> modelMapper.map(c, CategoryDto.class)).collect(Collectors.toList());
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return modelMapper.map(c, CategoryDto.class);
    }
}

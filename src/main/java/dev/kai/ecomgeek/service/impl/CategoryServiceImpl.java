package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.dto.response.CategoryResponse;
import dev.kai.ecomgeek.dto.response.UserResponse;
import dev.kai.ecomgeek.exception.BusinessException;
import dev.kai.ecomgeek.exception.ErrorCode;
import dev.kai.ecomgeek.mapper.CategoryMapper;
import dev.kai.ecomgeek.model.Category;
import dev.kai.ecomgeek.repository.CategoryRepository;
import dev.kai.ecomgeek.service.dao.CategoryDAO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryDAO {
    CategoryRepository categoryRepository;
    CategoryMapper categoryMapper;

    public Page<CategoryResponse> getAllCategories(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Category> categories = categoryRepository.findAll(pageable);
        if (categories.isEmpty()) {
            throw new BusinessException(ErrorCode.CATEGORY_EMPTY);
        }
        return categoryMapper.toResponsePage(categories);
    }
}

package dev.kai.ecomgeek.service.dao;

import dev.kai.ecomgeek.dto.response.CategoryResponse;
import dev.kai.ecomgeek.dto.response.UserResponse;
import org.springframework.data.domain.Page;

public interface CategoryDAO {
    Page<CategoryResponse> getAllCategories(int page, int size);
}

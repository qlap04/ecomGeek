package dev.kai.ecomgeek.mapper;

import dev.kai.ecomgeek.dto.response.CategoryResponse;
import dev.kai.ecomgeek.dto.response.UserResponse;
import dev.kai.ecomgeek.model.Category;
import dev.kai.ecomgeek.model.User;
import dev.kai.ecomgeek.repository.CategoryRepository;
import dev.kai.ecomgeek.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryMapper {

    ModelMapper modelMapper;
    RoleRepository roleRepository;
    CategoryRepository categoryRepository;

    CategoryResponse toCategoryResponse(Category category) {
        CategoryResponse categoryRes = modelMapper.map(category, CategoryResponse.class);
        return categoryRes;
    }
    public Page<CategoryResponse> toResponsePage(Page<Category> categories) {
        return categories.map(this::toCategoryResponse);
    }
}
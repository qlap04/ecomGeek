package dev.kai.ecomgeek.controller;

import dev.kai.ecomgeek.dto.response.ApiResponse;
import dev.kai.ecomgeek.dto.response.CategoryResponse;
import dev.kai.ecomgeek.dto.response.PageCategoryResponse;
import dev.kai.ecomgeek.service.impl.CategoryServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Validated
@Tag(name = "Category", description = "Category management")
public class CategoryController {
    CategoryServiceImpl categoryService;

    @Operation(summary = "Get all categories, A -> Z")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAuthority('PRIVILEGE_VIEW_CATEGORIES')")
    @GetMapping
    public ResponseEntity<ApiResponse<PageCategoryResponse<CategoryResponse>>> getAllCategories(
            @Parameter(description = "Page number (starts from 1)", example = "1")
            @RequestParam(defaultValue = "1")@Min(1) int page,
            @Parameter(example = "5")
            @RequestParam(defaultValue = "5") @Min(1) int size ) {
        log.debug("REST request to get all categories");

        int pageIndex = Math.max(page - 1, 0);

        Page<CategoryResponse> pageData = categoryService.getAllCategories(pageIndex, size);

        PageCategoryResponse<CategoryResponse> pageView = PageCategoryResponse.<CategoryResponse>builder()
                .categories(pageData.getContent())
                .page(page)
                .size(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();

        ApiResponse<PageCategoryResponse<CategoryResponse>> response = ApiResponse.success(pageView, "Get all Categories");

        return ResponseEntity.ok(response);

    }
}

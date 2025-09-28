package dev.kai.ecomgeek.controller;

import dev.kai.ecomgeek.dto.request.ProductCriteria;
import dev.kai.ecomgeek.dto.response.*;
import dev.kai.ecomgeek.model.Product;
import dev.kai.ecomgeek.service.impl.ProductServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Validated
@Tag(name = "Product", description = "Products management")
public class ProductController {
    ProductServiceImpl  productService;

    @Operation(
            summary = "Get all products with filtering",
            description = "Retrieve paginated list of products with optional filters")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAuthority('PRIVILEGE_VIEW_PRODUCT')")
    @GetMapping
    public ResponseEntity<ApiResponse<PageProductResponse<ProductResponse>>> getAllProducts (
            @ParameterObject @Valid ProductCriteria criteria,

            @Parameter(description = "Page number (starts from 1)", example = "1")
            @RequestParam(defaultValue = "1")@Min(1) int page,

            @Parameter(example = "5")
            @RequestParam(defaultValue = "5") @Min(1) int size ) {

        log.debug("REST request to get all products by criteria");

        int pageIndex = Math.max(page - 1, 0);

        Page<ProductResponse> pageData = productService.getAllProducts(criteria, pageIndex, size);

        PageProductResponse<ProductResponse> pageView = PageProductResponse.<ProductResponse>builder()
                .products(pageData.getContent())
                .page(page)
                .size(size)
                .totalElements(pageData.getTotalElements())
                .build();

        ApiResponse<PageProductResponse<ProductResponse>> response = ApiResponse.success(pageView, "Get products");

        return ResponseEntity.ok(response);
    }
}

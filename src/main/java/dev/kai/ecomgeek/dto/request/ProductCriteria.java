package dev.kai.ecomgeek.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCriteria {
    @Parameter(
            description = "Product full name (partial match)",
            example = "a"
    )
    @Size(max = 50, message = "PRODUCT_NAME_TOO_LONG")
    private String name;

    @Parameter(
            description = "Store name (partial match)",
            example = "a"
    )
    private String store;

    @Parameter(
            description = "Category name (partial match)",
            example = "Spo"
    )
    private String category;

    @Parameter(
            description = "Color (partial match)",
            example = "blue"
    )
    private String color;

}

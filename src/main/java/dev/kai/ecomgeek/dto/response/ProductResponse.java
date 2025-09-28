package dev.kai.ecomgeek.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    Long id;

    String name;

    String category;

    String size;

    String store;

    String color;

    BigDecimal price;

}

package dev.kai.ecomgeek.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PageProductResponse<T> {
    List<T> products;

    int page;

    int size;

    long totalElements;

    int totalPages;
}


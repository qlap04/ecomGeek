package dev.kai.ecomgeek.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PageUserResponse<T> {

    List<T> users;

    int page;

    int size;

    long totalElements;

    int totalPages;

}
package dev.kai.ecomgeek.mapper;

import dev.kai.ecomgeek.dto.response.CategoryResponse;
import dev.kai.ecomgeek.dto.response.ProductResponse;
import dev.kai.ecomgeek.dto.response.UserResponse;
import dev.kai.ecomgeek.model.Product;
import dev.kai.ecomgeek.model.User;
import dev.kai.ecomgeek.repository.CategoryRepository;
import dev.kai.ecomgeek.repository.StoreRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductMapper {
    ModelMapper modelMapper;

//    ProductResponse toProductResponse(Product product) {
//        ProductResponse productRes = modelMapper.map(product, ProductResponse.class);
//        // Safely handle lazy-loaded entities
//        if (product.getStore() != null) {
//            productRes.setStore(product.getStore().getName());
//        }
//
//        if (product.getCategory() != null) {
//            productRes.setCategory(product.getCategory().getName());
//        }
//
//        return productRes;
//
//    }
public ProductResponse toProductResponse(Product product) {
    ProductResponse.ProductResponseBuilder builder = ProductResponse.builder()
            .id(product.getId())
            .name(product.getName())
            .size(product.getSize())
            .color(product.getColor())
            .price(product.getPrice());

    // Safe lazy loading access cho store
    try {
        if (product.getStore() != null) {
            builder.store(product.getStore().getName());
        }
    } catch (Exception e) {
        builder.store("Unknown Store");
    }

    // Safe lazy loading access cho category
    try {
        if (product.getCategory() != null) {
            builder.category(product.getCategory().getName());
        }
    } catch (Exception e) {
        builder.category("Unknown Category");
    }

    return builder.build();
}

    public Page<ProductResponse> toResponsePage(Page<Product> products) {

        return products.map(this::toProductResponse);
    }
}

package dev.kai.ecomgeek.service.dao;

import dev.kai.ecomgeek.dto.request.ProductCriteria;
import dev.kai.ecomgeek.dto.response.ProductResponse;
import dev.kai.ecomgeek.model.Product;
import org.springframework.data.domain.Page;

public interface ProductDAO {
    Page<ProductResponse> getAllProducts(ProductCriteria criteria, int page, int size);
}

package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.dto.request.ProductCriteria;
import dev.kai.ecomgeek.dto.response.ProductResponse;
import dev.kai.ecomgeek.mapper.ProductMapper;
import dev.kai.ecomgeek.model.Product;
import dev.kai.ecomgeek.repository.ProductRepository;
import dev.kai.ecomgeek.service.dao.ProductDAO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import dev.kai.ecomgeek.specification.ProductSpecification;
import org.springframework.transaction.annotation.Transactional;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductDAO{
    ProductMapper productMapper;
    ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(ProductCriteria criteria, int page, int size) {

        Specification<Product> spec = ProductSpecification.isNotDeleted()
                .and(ProductSpecification.hasColor(criteria.getColor()))
                .and(ProductSpecification.hasName(criteria.getName()))
                .and(ProductSpecification.hasCategory(criteria.getCategory()))
                .and(ProductSpecification.hasStore(criteria.getStore()));

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));

        Page<Product> products = productRepository.findAll(spec, pageRequest);

        return productMapper.toResponsePage(products);
    }
}

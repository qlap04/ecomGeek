package dev.kai.ecomgeek.specification;
import dev.kai.ecomgeek.model.Category;
import dev.kai.ecomgeek.model.Product;
import dev.kai.ecomgeek.model.Store;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecification {

    public static Specification<Product> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("isDeleted"), false);
    }

    public static Specification<Product> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Product> hasColor(String color) {
        return (root, query, cb) -> {
            if (color == null || color.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("color")), "%" + color.toLowerCase() + "%");
        };
    }

    public static Specification<Product> hasStore(String store) {
        return (root, query, cb) -> {
            if (store == null || store.isBlank()) {
                return null;
            }
            // JOIN cho condition
            Join<Product, Store> storeJoin = root.join("store", JoinType.LEFT);

            // FETCH để load data (tránh trùng lặp nếu đã fetch)
            if (query.getResultType() != Long.class) { // Không fetch khi count query
                root.fetch("store", JoinType.LEFT);
            }

            return cb.like(cb.lower(storeJoin.get("name")), "%" + store.toLowerCase() + "%");
        };
    }

    public static Specification<Product> hasCategory(String category) {
        return (root, query, cb) -> {
            if (category == null || category.isBlank()) {
                return null;
            }
            Join<Product, Category> categoryJoin = root.join("category", JoinType.LEFT);

            if (query.getResultType() != Long.class) {
                root.fetch("category", JoinType.LEFT);
            }

            return cb.like(cb.lower(categoryJoin.get("name")), "%" + category.toLowerCase() + "%");
        };
    }

}

package dev.kai.ecomgeek.repository;

import dev.kai.ecomgeek.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    Optional<Store> findByIdAndIsDeletedFalse(Long id);
}

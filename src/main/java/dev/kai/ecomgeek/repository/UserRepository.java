package dev.kai.ecomgeek.repository;

import dev.kai.ecomgeek.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmailAndIsDeletedFalse(String email);

    Optional<User> findByIdAndIsDeletedFalse(Long id);

    Optional<User> findByIdCardAndIsDeletedFalse(String identityCard);

    Optional<User> findByNameAndIsDeletedFalse(String email);

    Boolean existsByEmail(String email);

    Boolean existsByIdCard(String idCard);

    Boolean existsByName(String name);
}

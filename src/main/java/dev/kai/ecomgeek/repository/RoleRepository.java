package dev.kai.ecomgeek.repository;

import dev.kai.ecomgeek.enums.RoleType;
import dev.kai.ecomgeek.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleNameAndIsDeletedFalse(RoleType roleName);
}

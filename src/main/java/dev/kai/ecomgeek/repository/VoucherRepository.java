package dev.kai.ecomgeek.repository;

import dev.kai.ecomgeek.model.Address;
import dev.kai.ecomgeek.model.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    List<Voucher> findByCodeIn(List<String> codes);
}

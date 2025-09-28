package dev.kai.ecomgeek.model;

import dev.kai.ecomgeek.enums.FeeType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "order_fees")
@Data
@EqualsAndHashCode(callSuper = true, exclude = {"order"})
@ToString(exclude = {"order"})
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderFee extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", nullable = false)
    private FeeType feeType;


    @Column(name = "fee_amount", precision = 19, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "description")
    private String description;
}

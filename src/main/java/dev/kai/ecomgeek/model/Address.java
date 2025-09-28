package dev.kai.ecomgeek.model;

import dev.kai.ecomgeek.enums.AddressType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Entity
@Table(name = "addresses")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder

public class Address extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(mappedBy = "address", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Store store;

    @Column(name = "street", length = 300)
    private String street;

    @Column(name = "commune", length = 100)
    private String commune;

    @Column(name = "district", length = 100)
    private String district;

    @Column(name = "province", length = 100)
    private String province;

    @Column(name = "country", length = 100)
    private String country = "Vietnam";

    @Enumerated(EnumType.STRING)
    @Column(name = "housing_type")
    private AddressType housingType;

    @Column(name = "is_default")
    private Boolean isDefault = false;
}

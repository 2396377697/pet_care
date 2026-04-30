package com.petcare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inventory_item")
public class InventoryItem extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 30)
    private String category;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Integer lowStockThreshold;

    @Column(precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(length = 20)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryStatus status;
}

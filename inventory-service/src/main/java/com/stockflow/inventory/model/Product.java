package com.stockflow.inventory.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Entity
@Table(name = "product", uniqueConstraints = {
        @UniqueConstraint(name = "uk_product_sku", columnNames = "sku")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true, length = 50)
    private String sku;


    @Column(nullable = false, length = 200)
    private String name;


    @Column(nullable = false, length = 100)
    private String category;


    @Column(name = "current_stock", nullable = false)
    private Integer currentStock;


    @Column(name = "min_stock", nullable = false)
    private Integer minStock;


    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
}

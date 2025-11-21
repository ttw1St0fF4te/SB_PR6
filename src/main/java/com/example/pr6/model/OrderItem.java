package com.example.pr6.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private ShopOrder order;

    @ManyToOne
    @JoinColumn(name = "product_stock_id", nullable = false)
    private ProductStock productStock;

    private int quantity;

    private BigDecimal price;
}

package com.nicolas.MarketPlace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

@Entity
@Where(clause = "active = 'ACTIVE'") // Filter to only get active products
@Table(name = "products")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String name;


    private String description;

    @Enumerated(EnumType.STRING)
    private Category category;


    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    private Long stock;

    @Enumerated(EnumType.STRING)
    private Active active;


}

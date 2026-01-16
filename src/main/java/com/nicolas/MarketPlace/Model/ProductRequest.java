package com.nicolas.MarketPlace.Model;

import com.nicolas.MarketPlace.entity.Category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    private String name;
    private String description;
    private Category category;
    private BigDecimal price;
    private Long ownerId;
    private Long stock;

}

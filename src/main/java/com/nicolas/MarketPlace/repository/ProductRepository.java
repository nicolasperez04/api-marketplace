package com.nicolas.MarketPlace.repository;

import com.nicolas.MarketPlace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

}

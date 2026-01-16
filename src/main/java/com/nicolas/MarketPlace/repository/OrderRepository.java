package com.nicolas.MarketPlace.repository;

import com.nicolas.MarketPlace.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}

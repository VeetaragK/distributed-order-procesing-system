package com.orderprocessing.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.orderprocessing.orderservice.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{
    
}

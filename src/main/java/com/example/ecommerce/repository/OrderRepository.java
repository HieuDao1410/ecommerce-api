package com.example.ecommerce.repository;

import com.example.ecommerce.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Don hang cua 1 user, moi nhat truoc
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}

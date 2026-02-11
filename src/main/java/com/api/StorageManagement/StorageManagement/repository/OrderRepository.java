package com.api.StorageManagement.StorageManagement.repository;

import com.api.StorageManagement.StorageManagement.entity.Order;
import com.api.StorageManagement.StorageManagement.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    List<Order> findByItemId(String itemId);

    List<Order> findByStatus(OrderStatus status);
}

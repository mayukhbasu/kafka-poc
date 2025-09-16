package com.trade.kafkaroyalitycalculation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trade.kafkaroyalitycalculation.entity.OrderEntity;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByOrderId(String orderId);

    List<OrderEntity> findByAuthorId(String authorId);

    List<OrderEntity> findByRegionAndOrderStatus(String region, String orderStatus);
}

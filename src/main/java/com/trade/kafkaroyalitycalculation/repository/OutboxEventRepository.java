package com.trade.kafkaroyalitycalculation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trade.kafkaroyalitycalculation.entity.OutboxEventEntity;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, Long> {
    List<OutboxEventEntity> findTop10ByStatusOrderByCreatedAtAsc(String status);
}


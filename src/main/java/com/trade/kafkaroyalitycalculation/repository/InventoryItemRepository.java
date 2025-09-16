package com.trade.kafkaroyalitycalculation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.trade.kafkaroyalitycalculation.entity.InventoryItemEntity;

import jakarta.persistence.LockModeType;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItemEntity, Long> {

    Optional<InventoryItemEntity> findByBookIdAndRegion(String bookId, String region);

    @Query("SELECT i FROM InventoryItemEntity i WHERE i.availableStock < i.threshold")
    List<InventoryItemEntity> findItemsBelowThreshold();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM InventoryItemEntity i WHERE i.bookId = :bookId AND i.region = :region")
    Optional<InventoryItemEntity> findByBookIdAndRegionForUpdate(String bookId, String region);
}
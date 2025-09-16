package com.trade.kafkaroyalitycalculation.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.trade.kafkaroyalitycalculation.entity.RoyaltyTransactionEntity;

@Repository
public interface RoyaltyTransactionRepository extends JpaRepository<RoyaltyTransactionEntity, Long> {

    Optional<RoyaltyTransactionEntity> findByOrderId(String orderId);

    List<RoyaltyTransactionEntity> findByAuthorIdAndStatus(String authorId, String status);
    @Query("SELECT SUM(r.royaltyAmount) FROM RoyaltyTransactionEntity r WHERE r.authorId = :authorId AND r.region = :region")
    BigDecimal getTotalRoyaltyByAuthorAndRegion(@Param("authorId") String authorId, @Param("region") String region);
}
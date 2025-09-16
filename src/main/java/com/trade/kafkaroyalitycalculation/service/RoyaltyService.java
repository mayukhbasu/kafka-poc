package com.trade.kafkaroyalitycalculation.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trade.kafkaroyalitycalculation.entity.RoyaltyTransactionEntity;
import com.trade.kafkaroyalitycalculation.repository.RoyaltyTransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoyaltyService {

    private final RoyaltyTransactionRepository royaltyRepository;

    @Transactional
    public RoyaltyTransactionEntity recordRoyalty(RoyaltyTransactionEntity royaltyTransactionEntity) {
        return royaltyRepository.save(royaltyTransactionEntity);
    }

    @Transactional(readOnly = true)
    public RoyaltyTransactionEntity getRoyalityByOrderId(String orderId) {
        return royaltyRepository.findByOrderId(orderId).orElseThrow(() -> new RuntimeException("Royality not found"));
    }

    @Transactional(readOnly = true)
    public List<RoyaltyTransactionEntity> getRoyalityPendingByAuthor(String authorId) {
        return royaltyRepository.findByAuthorIdAndStatus(authorId, "PENDING");
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalRoyalityByAuthorAndRegion(String authorId, String region) {
        return royaltyRepository.getTotalRoyaltyByAuthorAndRegion(authorId, region);
    }

    @Transactional
    public void markAsPaid(String orderId) {
        RoyaltyTransactionEntity entity = getRoyalityByOrderId(orderId);
        entity.setStatus("PAID");
        royaltyRepository.save(entity);
    }
}

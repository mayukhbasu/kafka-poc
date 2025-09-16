package com.trade.kafkaroyalitycalculation.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trade.kafkaroyalitycalculation.entity.RoyaltyTransactionEntity;
import com.trade.kafkaroyalitycalculation.service.RoyaltyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/royalties")
@RequiredArgsConstructor
public class RoyaltyController {
    

    private final RoyaltyService royaltyService;

    @PostMapping
    public ResponseEntity<RoyaltyTransactionEntity> recordRoyalty(@RequestBody RoyaltyTransactionEntity royalty) {
        return ResponseEntity.ok(royaltyService.recordRoyalty(royalty));
    }
    @GetMapping("/order/{orderId}")
    public ResponseEntity<RoyaltyTransactionEntity> getRoyaltyByOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(royaltyService.getRoyalityByOrderId(orderId));
    }

    @GetMapping("/author/{authorId}/pending")
    public ResponseEntity<List<RoyaltyTransactionEntity>> getPendingRoyalties(@PathVariable String authorId) {
        return ResponseEntity.ok(royaltyService.getRoyalityPendingByAuthor(authorId));
    }

    @GetMapping("/author/{authorId}/region/{region}/total")
    public ResponseEntity<BigDecimal> getTotalRoyaltyByRegion(
            @PathVariable String authorId,
            @PathVariable String region) {
        return ResponseEntity.ok(royaltyService.getTotalRoyalityByAuthorAndRegion(authorId, region));
    }
}

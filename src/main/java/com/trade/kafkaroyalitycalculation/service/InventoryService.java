package com.trade.kafkaroyalitycalculation.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trade.kafkaroyalitycalculation.entity.InventoryItemEntity;
import com.trade.kafkaroyalitycalculation.kafka.events.StockBelowThresholdEvent;
import com.trade.kafkaroyalitycalculation.kafka.producer.StockBelowThresholdEventProducer;
import com.trade.kafkaroyalitycalculation.repository.InventoryItemRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository inventoryRepository;
    private final StockBelowThresholdEventProducer stockAlertProducer;

    /**
     * ✅ Cached lookup for a single book-region stock
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "inventoryStock", key = "#bookId + ':' + #region", unless = "#result == null")
    public InventoryItemEntity findStock(String bookId, String region) {
        return inventoryRepository.findByBookIdAndRegion(bookId, region).orElse(null);
    }

    /**
     * ✅ Cached list of all low stock items
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "lowStockCache", unless = "#result == null")
    public List<InventoryItemEntity> getItemsBelowThreshold() {
        return inventoryRepository.findItemsBelowThreshold();
    }

    /**
     * ✅ Adjust stock with eviction of both single-stock and low-stock caches
     */
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "inventoryStock", key = "#bookId + ':' + #region"),
        @CacheEvict(value = "lowStockCache", allEntries = true)
    })
    public InventoryItemEntity adjustStock(String bookId, String region, int qty) {
        InventoryItemEntity inventoryItem = inventoryRepository.findByBookIdAndRegionForUpdate(bookId, region)
                .orElseThrow(() -> new RuntimeException("Book not found in this region"));

        if (inventoryItem.getAvailableStock() < qty) {
            throw new IllegalStateException("Insufficient stock for book: " + bookId);
        }

        // 🚫 Block if stock already at/below threshold
        if (inventoryItem.getAvailableStock() <= inventoryItem.getThreshold()) {
            throw new IllegalStateException("Stock is below threshold for book: " + bookId + ". Adjustments stopped.");
        }

        // Adjust stock
        inventoryItem.setAvailableStock(inventoryItem.getAvailableStock() - qty);
        InventoryItemEntity saved = inventoryRepository.save(inventoryItem);

        // Publish alert if stock critical
        if (saved.getAvailableStock() < saved.getThreshold()) {
            stockAlertProducer.publish(StockBelowThresholdEvent.builder()
                    .bookId(saved.getBookId())
                    .region(saved.getRegion())
                    .currentStock(saved.getAvailableStock())
                    .threshold(saved.getThreshold())
                    .triggeredAt(LocalDateTime.now())
                    .correlationId(UUID.randomUUID().toString())
                    .source("InventoryService")
                    .build());
            log.warn("⚠️ Low stock event published for bookId={} region={}", saved.getBookId(), saved.getRegion());
        }

        return saved;
    }

    /**
     * ✅ Restock with eviction of both caches
     */
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = "inventoryStock", key = "#bookId + ':' + #region"),
        @CacheEvict(value = "lowStockCache", allEntries = true)
    })
    public InventoryItemEntity restock(String bookId, String region, int qty) {
        InventoryItemEntity item = inventoryRepository
                .findByBookIdAndRegion(bookId, region)
                .orElseGet(() -> InventoryItemEntity.builder()
                        .bookId(bookId)
                        .region(region)
                        .availableStock(0)
                        .threshold(5)
                        .lastUpdated(LocalDateTime.now())
                        .build());

        item.setAvailableStock(item.getAvailableStock() + qty);
        item.setLastUpdated(LocalDateTime.now());
        log.info("♻️ Restocking bookId={} region={} qty={} | newStock={}", 
         bookId, region, qty, item.getAvailableStock());
        return inventoryRepository.save(item);
    }
}

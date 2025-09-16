package com.trade.kafkaroyalitycalculation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trade.kafkaroyalitycalculation.entity.InventoryItemEntity;
import com.trade.kafkaroyalitycalculation.service.InventoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory API", description = "Manage book stock across regions")
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "Get all low-stock items",
               description = "Returns a list of inventory items where stock is below the defined threshold")
    @ApiResponse(responseCode = "200", description = "List of low-stock items")
    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryItemEntity>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getItemsBelowThreshold());
    }

    @Operation(summary = "Find stock by Book & Region",
               description = "Fetches the stock details for a given book in a specific region")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Inventory found",
                     content = @Content(schema = @Schema(implementation = InventoryItemEntity.class))),
        @ApiResponse(responseCode = "404", description = "Book not found in the given region")
    })
    public ResponseEntity<InventoryItemEntity> findInventory(@PathVariable String bookId, @PathVariable String region) {
        return ResponseEntity.ok(inventoryService.findStock(bookId, region));
    }

    @Operation(summary = "Decrease stock",
               description = "Decrease available stock of a book in a region after a sale")
    @PostMapping("/{bookId}/{region}/decrease")
    public ResponseEntity<InventoryItemEntity> decreaseStock(
            @PathVariable String bookId,
            @PathVariable String region,
            @RequestParam int qty) {
        return ResponseEntity.ok(inventoryService.adjustStock(bookId, region, qty));
    }

    @Operation(summary = "Increase stock",
               description = "Restock a book in a region")
    @PostMapping("/{bookId}/{region}/increase")
    public ResponseEntity<InventoryItemEntity> increaseStock(
            @PathVariable String bookId,
            @PathVariable String region,
            @RequestParam int qty) {

        return ResponseEntity.ok(inventoryService.restock(bookId, region, qty));
    }
}

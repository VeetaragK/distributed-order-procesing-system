package com.orderprocessing.inventory_service.controller;

import com.orderprocessing.inventory_service.dto.*;
import com.orderprocessing.inventory_service.service.InventoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Add inventory
    @PostMapping
    public ResponseEntity<InventoryResponse> addInventory(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.addInventory(request));
    }   

    // Get inventory by SKU
    @GetMapping("/{sku}")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable String sku) {
        return ResponseEntity.ok(
                inventoryService.getInventory(sku)
        );
    }

    // Get all inventory
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {
        return ResponseEntity.ok(
                inventoryService.getAllInventory()
        );
    }

    // Increase stock
    @PutMapping("/{sku}")
    public ResponseEntity<InventoryResponse> updateStock(@PathVariable String sku, @Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(
                inventoryService.updateStock(sku, request)
        );
    }

    // Reserve stock
    @PostMapping("/reserve")
    public ResponseEntity<ReservationResponse> reserveStock(@Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.ok(
                inventoryService.reserveStock(request)
        );
    }

    // Release stock
    @PostMapping("/release/{orderId}/{sku}")
    public ResponseEntity<ReservationResponse> releaseStock(@PathVariable Long orderId, @PathVariable String sku) {
        return ResponseEntity.ok(
                inventoryService.releaseStock(orderId, sku)
        );
    }

    // Confirm reservation
    @PostMapping("/confirm/{orderId}/{sku}")
    public ResponseEntity<ReservationResponse> confirmReservation(@PathVariable Long orderId, @PathVariable String sku) {
        return ResponseEntity.ok(
                inventoryService.confirmReservation(orderId, sku)
        );
    }
}

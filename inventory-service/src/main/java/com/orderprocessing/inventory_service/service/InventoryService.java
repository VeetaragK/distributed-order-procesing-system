
package com.orderprocessing.inventory_service.service;

import com.orderprocessing.inventory_service.dto.*;
import com.orderprocessing.inventory_service.entity.*;
import com.orderprocessing.inventory_service.enums.ReservationStatus;
import com.orderprocessing.inventory_service.exception.*;
import com.orderprocessing.inventory_service.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryService(
            InventoryItemRepository inventoryRepository,
            InventoryReservationRepository reservationRepository) {
        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
    }

    // Add new inventory
    @Transactional
    public InventoryResponse addInventory(InventoryRequest request) {

        if (inventoryRepository.existsBySku(request.sku())) {
            throw new DuplicateProductException(request.sku());
        }

        InventoryItem item = new InventoryItem(
                request.sku(),
                request.availableQuantity());

        item = inventoryRepository.save(item);

        return mapToResponse(item);
    }

    // Get inventory by SKU
    @Transactional(readOnly = true)
    public InventoryResponse getInventory(String sku) {

        InventoryItem item = inventoryRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        return mapToResponse(item);
    }

    // Get all inventory
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Increase available stock
    @Transactional
    public InventoryResponse updateStock(
            String sku,
            StockUpdateRequest request) {

        InventoryItem item = inventoryRepository.findBySkuForUpdate(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        item.setAvailableQuantity(
                item.getAvailableQuantity() + request.quantity());

        return mapToResponse(inventoryRepository.save(item));
    }

    // Reserve stock for an order
    @Transactional
    public ReservationResponse reserveStock(ReservationRequest request) {

        var existing = reservationRepository.findByOrderIdAndSku(
                request.orderId(),
                request.sku());

        if (existing.isPresent()) {
            InventoryReservation reservation = existing.get();

            if (reservation.getQuantity().equals(request.quantity())
                    && reservation.getStatus() == ReservationStatus.RESERVED) {

                return reservationResponse(
                        reservation,
                        "Reservation already exists",
                        false);
            }

            throw new IllegalStateException(
                    "A reservation already exists for this order and SKU");
        }

        InventoryItem item = inventoryRepository
                .findBySkuForUpdate(request.sku())
                .orElseThrow(
                        () -> new ProductNotFoundException(request.sku()));

        if (item.getAvailableQuantity() < request.quantity()) {
            throw new InsufficientStockException(request.sku());
        }

        item.setAvailableQuantity(
                item.getAvailableQuantity() - request.quantity());

        item.setReservedQuantity(
                item.getReservedQuantity() + request.quantity());

        inventoryRepository.save(item);

        InventoryReservation reservation = new InventoryReservation(
                request.orderId(),
                request.sku(),
                request.quantity(),
                ReservationStatus.RESERVED);

        reservation = reservationRepository.save(reservation);

        return reservationResponse(
                reservation,
                "Inventory successfully reserved",
                true);
    }

    // Release reserved stock
    @Transactional
    public ReservationResponse releaseStock(
            Long orderId,
            String sku) {

        InventoryReservation reservation = reservationRepository
                .findByOrderIdAndSku(orderId, sku)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return reservationResponse(
                    reservation,
                    "Reservation already released",
                    false);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only RESERVED inventory can be released");
        }

        InventoryItem item = inventoryRepository.findBySkuForUpdate(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        item.setAvailableQuantity(
                item.getAvailableQuantity() + reservation.getQuantity());

        item.setReservedQuantity(
                item.getReservedQuantity() - reservation.getQuantity());

        reservation.setStatus(ReservationStatus.RELEASED);

        inventoryRepository.save(item);
        reservationRepository.save(reservation);

        return reservationResponse(
                reservation,
                "Inventory successfully released",
                false);
    }

    // Confirm reservation and permanently consume reserved stock
    @Transactional
    public ReservationResponse confirmReservation(
            Long orderId,
            String sku) {

        InventoryReservation reservation = reservationRepository
                .findByOrderIdAndSku(orderId, sku)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return reservationResponse(
                    reservation,
                    "Reservation already confirmed",
                    false);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only RESERVED inventory can be confirmed");
        }

        InventoryItem item = inventoryRepository.findBySkuForUpdate(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        item.setReservedQuantity(
                item.getReservedQuantity() - reservation.getQuantity());

        reservation.setStatus(ReservationStatus.CONFIRMED);

        inventoryRepository.save(item);
        reservationRepository.save(reservation);

        return reservationResponse(
                reservation,
                "Reservation successfully confirmed",
                false);
    }

    // Map entity to response DTO
    private InventoryResponse mapToResponse(InventoryItem item) {
        return new InventoryResponse(
                item.getId(),
                item.getSku(),
                item.getAvailableQuantity(),
                item.getReservedQuantity(),
                item.getUpdatedAt());
    }

    // Map reservation entity to response DTO
    private ReservationResponse reservationResponse(
            InventoryReservation reservation,
            String message,
            boolean newlyReserved) {

        return new ReservationResponse(
                reservation.getOrderId(),
                reservation.getSku(),
                reservation.getQuantity(),
                reservation.getStatus(),
                message,
                newlyReserved);
    }
}

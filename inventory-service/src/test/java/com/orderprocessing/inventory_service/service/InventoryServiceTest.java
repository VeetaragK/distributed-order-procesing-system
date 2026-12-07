package com.orderprocessing.inventory_service.service;

import com.orderprocessing.inventory_service.dto.*;
import com.orderprocessing.inventory_service.entity.*;
import com.orderprocessing.inventory_service.enums.ReservationStatus;
import com.orderprocessing.inventory_service.exception.*;
import com.orderprocessing.inventory_service.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryItemRepository inventoryRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private InventoryItem item;

    @BeforeEach
    void setUp() {
        item = new InventoryItem("LAPTOP", 50);
    }

    // ADD INVENTORY

    @Test
    void addInventory_success() {
        InventoryRequest request = new InventoryRequest("LAPTOP", 50);

        when(inventoryRepository.existsBySku("LAPTOP")).thenReturn(false);
        when(inventoryRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response = inventoryService.addInventory(request);

        assertEquals("LAPTOP", response.sku());
        assertEquals(50, response.availableQuantity());

        verify(inventoryRepository).save(any(InventoryItem.class));
    }

    @Test
    void addInventory_duplicateSku() {
        InventoryRequest request = new InventoryRequest("LAPTOP", 50);

        when(inventoryRepository.existsBySku("LAPTOP")).thenReturn(true);

        assertThrows(
                DuplicateProductException.class,
                () -> inventoryService.addInventory(request)
        );

        verify(inventoryRepository, never()).save(any());
    }

    // GET INVENTORY

    @Test
    void getInventory_success() {
        when(inventoryRepository.findBySku("LAPTOP"))
                .thenReturn(Optional.of(item));

        InventoryResponse response = inventoryService.getInventory("LAPTOP");

        assertEquals("LAPTOP", response.sku());
        assertEquals(50, response.availableQuantity());
    }

    @Test
    void getInventory_notFound() {
        when(inventoryRepository.findBySku("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> inventoryService.getInventory("UNKNOWN")
        );
    }

    // GET ALL INVENTORY

    @Test
    void getAllInventory_success() {
        InventoryItem second = new InventoryItem("MOUSE", 100);

        when(inventoryRepository.findAll())
                .thenReturn(List.of(item, second));

        List<InventoryResponse> response =
                inventoryService.getAllInventory();

        assertEquals(2, response.size());
        assertEquals("LAPTOP", response.get(0).sku());
        assertEquals("MOUSE", response.get(1).sku());
    }

    @Test
    void getAllInventory_empty() {
        when(inventoryRepository.findAll()).thenReturn(List.of());

        List<InventoryResponse> response =
                inventoryService.getAllInventory();

        assertTrue(response.isEmpty());
    }

    // UPDATE STOCK

    @Test
    void updateStock_success() {
        StockUpdateRequest request = new StockUpdateRequest(20);

        when(inventoryRepository.findBySkuForUpdate("LAPTOP"))
                .thenReturn(Optional.of(item));

        when(inventoryRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response =
                inventoryService.updateStock("LAPTOP", request);

        assertEquals(70, response.availableQuantity());
        verify(inventoryRepository).save(item);
    }

    @Test
    void updateStock_notFound() {
        StockUpdateRequest request = new StockUpdateRequest(20);

        when(inventoryRepository.findBySkuForUpdate("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> inventoryService.updateStock("UNKNOWN", request)
        );
    }

    // RESERVE STOCK

    @Test
    void reserveStock_success() {
        ReservationRequest request =
                new ReservationRequest(101L, "LAPTOP", 5);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.empty());

        when(inventoryRepository.findBySkuForUpdate("LAPTOP"))
                .thenReturn(Optional.of(item));

        when(inventoryRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationRepository.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                inventoryService.reserveStock(request);

        assertEquals(45, item.getAvailableQuantity());
        assertEquals(5, item.getReservedQuantity());
        assertEquals(ReservationStatus.RESERVED, response.status());
        assertTrue(response.newlyReserved());
    }

    @Test
    void reserveStock_insufficientStock() {
        ReservationRequest request =
                new ReservationRequest(101L, "LAPTOP", 100);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.empty());

        when(inventoryRepository.findBySkuForUpdate("LAPTOP"))
                .thenReturn(Optional.of(item));

        assertThrows(
                InsufficientStockException.class,
                () -> inventoryService.reserveStock(request)
        );

        assertEquals(50, item.getAvailableQuantity());
        assertEquals(0, item.getReservedQuantity());

        verify(inventoryRepository, never()).save(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveStock_productNotFound() {
        ReservationRequest request =
                new ReservationRequest(101L, "UNKNOWN", 5);

        when(reservationRepository.findByOrderIdAndSku(101L, "UNKNOWN"))
                .thenReturn(Optional.empty());

        when(inventoryRepository.findBySkuForUpdate("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> inventoryService.reserveStock(request)
        );
    }

    @Test
    void reserveStock_existingReservation() {
        InventoryReservation existing =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RESERVED);

        ReservationRequest request =
                new ReservationRequest(101L, "LAPTOP", 5);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(existing));

        ReservationResponse response =
                inventoryService.reserveStock(request);

        assertEquals(ReservationStatus.RESERVED, response.status());
        assertFalse(response.newlyReserved());

        verify(inventoryRepository, never()).save(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveStock_existingReservationWithDifferentQuantity() {
        InventoryReservation existing =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RESERVED);

        ReservationRequest request =
                new ReservationRequest(101L, "LAPTOP", 10);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(existing));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.reserveStock(request)
        );
    }

    // RELEASE STOCK

    @Test
    void releaseStock_success() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RESERVED);

        item.setReservedQuantity(5);
        item.setAvailableQuantity(45);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.findBySkuForUpdate("LAPTOP"))
                .thenReturn(Optional.of(item));

        when(inventoryRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationRepository.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                inventoryService.releaseStock(101L, "LAPTOP");

        assertEquals(50, item.getAvailableQuantity());
        assertEquals(0, item.getReservedQuantity());
        assertEquals(ReservationStatus.RELEASED, response.status());
    }

    @Test
    void releaseStock_alreadyReleased() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RELEASED);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        ReservationResponse response =
                inventoryService.releaseStock(101L, "LAPTOP");

        assertEquals(ReservationStatus.RELEASED, response.status());

        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void releaseStock_reservationNotFound() {
        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.releaseStock(101L, "LAPTOP")
        );
    }

    @Test
    void releaseStock_invalidStatus() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.CONFIRMED);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.releaseStock(101L, "LAPTOP")
        );
    }

    // CONFIRM RESERVATION

    @Test
    void confirmReservation_success() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RESERVED);

        item.setReservedQuantity(5);
        item.setAvailableQuantity(45);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.findBySkuForUpdate("LAPTOP"))
                .thenReturn(Optional.of(item));

        when(inventoryRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationRepository.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                inventoryService.confirmReservation(101L, "LAPTOP");

        assertEquals(0, item.getReservedQuantity());
        assertEquals(45, item.getAvailableQuantity());
        assertEquals(ReservationStatus.CONFIRMED, response.status());
    }

    @Test
    void confirmReservation_alreadyConfirmed() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.CONFIRMED);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        ReservationResponse response =
                inventoryService.confirmReservation(101L, "LAPTOP");

        assertEquals(ReservationStatus.CONFIRMED, response.status());

        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void confirmReservation_notFound() {
        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.confirmReservation(101L, "LAPTOP")
        );
    }

    @Test
    void confirmReservation_invalidStatus() {
        InventoryReservation reservation =
                new InventoryReservation(
                        101L, "LAPTOP", 5, ReservationStatus.RELEASED);

        when(reservationRepository.findByOrderIdAndSku(101L, "LAPTOP"))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.confirmReservation(101L, "LAPTOP")
        );
    }
}

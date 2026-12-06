package com.stockroom.inventory;

import com.stockroom.inventory.api.InventoryDtos.CreateProductRequest;
import com.stockroom.inventory.api.InventoryDtos.CreateReservationRequest;
import com.stockroom.inventory.api.InventoryDtos.ReservationStatusRequest;
import com.stockroom.inventory.api.InventoryDtos.StockAdjustmentRequest;
import com.stockroom.inventory.model.Reservation.Status;
import com.stockroom.inventory.repository.ProductRepository;
import com.stockroom.inventory.repository.ReservationRepository;
import com.stockroom.inventory.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class InventoryServiceTest {
    @Autowired
    private InventoryService inventory;
    @Autowired
    private ProductRepository products;
    @Autowired
    private ReservationRepository reservations;

    @BeforeEach
    void clearData() {
        reservations.deleteAll();
        products.deleteAll();
    }

    @Test
    void reservationCannotExceedAvailableStock() {
        var product = addProduct(5);

        inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-1", 4));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-2", 2)));

        assertEquals("Only 1 units are available for this item.", error.getMessage());
        assertEquals(1, inventory.listProducts().get(0).available());
    }

    @Test
    void fulfillingDeductsStockAndReleasingMakesStockAvailableAgain() {
        var product = addProduct(10);
        var fulfilled = inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-1", 3));
        inventory.updateReservationStatus(fulfilled.id(), new ReservationStatusRequest(Status.FULFILLED));
        assertEquals(7, inventory.listProducts().get(0).onHand());

        var released = inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-2", 4));
        inventory.updateReservationStatus(released.id(), new ReservationStatusRequest(Status.RELEASED));
        assertEquals(7, inventory.listProducts().get(0).onHand());
        assertEquals(7, inventory.listProducts().get(0).available());
    }

    @Test
    void stockCannotBeReducedBelowActiveReservations() {
        var product = addProduct(8);
        inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-1", 5));

        assertThrows(IllegalArgumentException.class,
                () -> inventory.adjustStock(product.id(), new StockAdjustmentRequest(-4)));
        assertEquals(8, inventory.listProducts().get(0).onHand());
    }

    @Test
    void reservationsCanMoveAnItemBelowItsReorderPoint() {
        var product = addProduct(8);

        inventory.createReservation(new CreateReservationRequest(product.id(), "ORD-1", 7));

        var updated = inventory.listProducts().get(0);
        assertEquals(1, updated.available());
        assertEquals("LOW", updated.stockStatus());
    }

    private com.stockroom.inventory.api.InventoryDtos.ProductView addProduct(int onHand) {
        return inventory.createProduct(new CreateProductRequest("TST-1", "Test item", "Home", "Aisle 1",
                onHand, 2, new BigDecimal("12.00")));
    }
}

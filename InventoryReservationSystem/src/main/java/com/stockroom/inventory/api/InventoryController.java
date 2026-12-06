package com.stockroom.inventory.api;

import com.stockroom.inventory.api.InventoryDtos.CreateProductRequest;
import com.stockroom.inventory.api.InventoryDtos.CreateReservationRequest;
import com.stockroom.inventory.api.InventoryDtos.DashboardView;
import com.stockroom.inventory.api.InventoryDtos.ProductView;
import com.stockroom.inventory.api.InventoryDtos.ReservationStatusRequest;
import com.stockroom.inventory.api.InventoryDtos.ReservationView;
import com.stockroom.inventory.api.InventoryDtos.StockAdjustmentRequest;
import com.stockroom.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InventoryController {
    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/dashboard")
    public DashboardView dashboard() {
        return inventory.dashboard();
    }

    @GetMapping("/products")
    public List<ProductView> products() {
        return inventory.listProducts();
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductView createProduct(@Valid @RequestBody CreateProductRequest request) {
        return inventory.createProduct(request);
    }

    @PostMapping("/products/{id}/stock-adjustments")
    public ProductView adjustStock(@PathVariable Long id, @Valid @RequestBody StockAdjustmentRequest request) {
        return inventory.adjustStock(id, request);
    }

    @GetMapping("/reservations")
    public List<ReservationView> reservations() {
        return inventory.listReservations();
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationView createReservation(@Valid @RequestBody CreateReservationRequest request) {
        return inventory.createReservation(request);
    }

    @PatchMapping("/reservations/{id}")
    public ReservationView updateReservation(@PathVariable Long id,
                                             @Valid @RequestBody ReservationStatusRequest request) {
        return inventory.updateReservationStatus(id, request);
    }
}

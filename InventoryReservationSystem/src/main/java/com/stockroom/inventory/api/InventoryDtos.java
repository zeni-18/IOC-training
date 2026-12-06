package com.stockroom.inventory.api;

import com.stockroom.inventory.model.Reservation;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class InventoryDtos {
    private InventoryDtos() {
    }

    public record CreateProductRequest(
            @NotBlank @Size(max = 40) String sku,
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 80) String category,
            @NotBlank @Size(max = 60) String location,
            @Min(0) int onHand,
            @Min(0) int reorderLevel,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice) {
    }

    public record CreateReservationRequest(
            @NotNull Long productId,
            @NotBlank @Size(max = 120) String reference,
            @Positive int quantity) {
    }

    public record StockAdjustmentRequest(int amount) {
    }

    public record ReservationStatusRequest(@NotNull Reservation.Status status) {
    }

    public record ProductView(Long id, String sku, String name, String category, String location,
                              int onHand, long reserved, long available, int reorderLevel,
                              BigDecimal unitPrice, String stockStatus) {
    }

    public record ReservationView(Long id, Long productId, String productName, String sku,
                                  String reference, int quantity, Reservation.Status status,
                                  Instant createdAt) {
    }

    public record DashboardView(long productCount, long totalUnits, long reservedUnits,
                                long activeReservations, long lowStockCount,
                                List<ProductView> lowStockProducts,
                                List<ReservationView> recentReservations) {
    }
}

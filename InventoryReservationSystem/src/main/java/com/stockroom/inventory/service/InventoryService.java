package com.stockroom.inventory.service;

import com.stockroom.inventory.api.InventoryDtos.CreateProductRequest;
import com.stockroom.inventory.api.InventoryDtos.CreateReservationRequest;
import com.stockroom.inventory.api.InventoryDtos.DashboardView;
import com.stockroom.inventory.api.InventoryDtos.ProductView;
import com.stockroom.inventory.api.InventoryDtos.ReservationStatusRequest;
import com.stockroom.inventory.api.InventoryDtos.ReservationView;
import com.stockroom.inventory.api.InventoryDtos.StockAdjustmentRequest;
import com.stockroom.inventory.model.Product;
import com.stockroom.inventory.model.Reservation;
import com.stockroom.inventory.model.Reservation.Status;
import com.stockroom.inventory.repository.ProductRepository;
import com.stockroom.inventory.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventoryService {
    private final ProductRepository products;
    private final ReservationRepository reservations;

    public InventoryService(ProductRepository products, ReservationRepository reservations) {
        this.products = products;
        this.reservations = reservations;
    }

    @Transactional(readOnly = true)
    public List<ProductView> listProducts() {
        return products.findAll().stream().map(this::toProductView).toList();
    }

    @Transactional
    public ProductView createProduct(CreateProductRequest request) {
        if (products.existsBySkuIgnoreCase(request.sku().trim())) {
            throw new IllegalArgumentException("A product with SKU " + request.sku().trim() + " already exists.");
        }
        Product product = new Product(request.sku(), request.name(), request.category(), request.location(),
                request.onHand(), request.reorderLevel(), request.unitPrice());
        return toProductView(products.save(product));
    }

    @Transactional
    public ProductView adjustStock(Long productId, StockAdjustmentRequest request) {
        if (request.amount() == 0) {
            throw new IllegalArgumentException("Enter a stock adjustment other than zero.");
        }
        Product product = findProductForUpdate(productId);
        long reserved = reservedFor(productId);
        long newOnHand = (long) product.getOnHand() + request.amount();
        if (newOnHand < reserved) {
            throw new IllegalArgumentException("Stock cannot be reduced below " + reserved + " reserved units.");
        }
        if (newOnHand > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity is too large.");
        }
        product.adjustStock(request.amount());
        return toProductView(product);
    }

    @Transactional(readOnly = true)
    public List<ReservationView> listReservations() {
        return reservations.findAllByOrderByCreatedAtDesc().stream().map(this::toReservationView).toList();
    }

    @Transactional
    public ReservationView createReservation(CreateReservationRequest request) {
        Product product = findProductForUpdate(request.productId());
        long available = product.getOnHand() - reservedFor(product.getId());
        if (request.quantity() > available) {
            throw new IllegalArgumentException("Only " + available + " units are available for this item.");
        }
        Reservation reservation = reservations.save(
                new Reservation(product, request.reference(), request.quantity()));
        return toReservationView(reservation);
    }

    @Transactional
    public ReservationView updateReservationStatus(Long reservationId, ReservationStatusRequest request) {
        Reservation reservation = reservations.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new NoSuchElementException("Reservation " + reservationId + " was not found."));
        if (reservation.getStatus() != Status.ACTIVE) {
            throw new IllegalArgumentException("Only active reservations can be updated.");
        }
        if (request.status() == Status.ACTIVE) {
            throw new IllegalArgumentException("Choose fulfilled or released for an active reservation.");
        }
        Product product = findProductForUpdate(reservation.getProduct().getId());
        reservation.setStatus(request.status());
        if (request.status() == Status.FULFILLED) {
            product.adjustStock(-reservation.getQuantity());
        }
        return toReservationView(reservation);
    }

    @Transactional(readOnly = true)
    public DashboardView dashboard() {
        List<ProductView> productViews = listProducts();
        List<ReservationView> recent = reservations.findAllByOrderByCreatedAtDesc().stream()
                .limit(6).map(this::toReservationView).toList();
        long totalUnits = productViews.stream().mapToLong(ProductView::onHand).sum();
        return new DashboardView(
                products.count(),
                totalUnits,
                reservations.sumQuantityByStatus(Status.ACTIVE),
                reservations.countByStatus(Status.ACTIVE),
                productViews.stream().filter(p -> p.available() <= p.reorderLevel()).count(),
                productViews.stream().filter(p -> p.available() <= p.reorderLevel()).limit(5).toList(),
                recent);
    }

    private Product findProductForUpdate(Long productId) {
        return products.findByIdForUpdate(productId)
                .orElseThrow(() -> new NoSuchElementException("Product " + productId + " was not found."));
    }

    private long reservedFor(Long productId) {
        return reservations.sumQuantityByProductAndStatus(productId, Status.ACTIVE);
    }

    private ProductView toProductView(Product product) {
        long reserved = reservedFor(product.getId());
        long available = product.getOnHand() - reserved;
        String stockStatus = available == 0 && product.getOnHand() > 0
                ? "RESERVED" : available <= product.getReorderLevel() ? "LOW" : "IN_STOCK";
        return new ProductView(product.getId(), product.getSku(), product.getName(), product.getCategory(),
                product.getLocation(), product.getOnHand(), reserved, available, product.getReorderLevel(),
                product.getUnitPrice(), stockStatus);
    }

    private ReservationView toReservationView(Reservation reservation) {
        Product product = reservation.getProduct();
        return new ReservationView(reservation.getId(), product.getId(), product.getName(), product.getSku(),
                reservation.getReference(), reservation.getQuantity(), reservation.getStatus(),
                reservation.getCreatedAt());
    }
}

package com.stockroom.inventory.repository;

import com.stockroom.inventory.model.Reservation;
import com.stockroom.inventory.model.Reservation.Status;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByCreatedAtDesc();
    long countByStatus(Status status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservation r where r.id = :id")
    java.util.Optional<Reservation> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(r.quantity), 0) from Reservation r where r.status = :status")
    long sumQuantityByStatus(@Param("status") Status status);

    @Query("select coalesce(sum(r.quantity), 0) from Reservation r " +
            "where r.product.id = :productId and r.status = :status")
    long sumQuantityByProductAndStatus(@Param("productId") Long productId, @Param("status") Status status);
}

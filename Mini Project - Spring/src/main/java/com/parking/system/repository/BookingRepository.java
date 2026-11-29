package com.parking.system.repository;

import com.parking.system.entity.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByParkingSlotId(Long slotId);

    List<Booking> findAllByOrderByIdDesc();
}

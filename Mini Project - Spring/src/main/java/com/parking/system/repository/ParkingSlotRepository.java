package com.parking.system.repository;

import com.parking.system.entity.ParkingSlot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    Optional<ParkingSlot> findBySlotNumberIgnoreCase(String slotNumber);

    List<ParkingSlot> findByStatusIgnoreCase(String status);

    long countByStatusIgnoreCase(String status);
}

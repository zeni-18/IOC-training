package com.parking.system.service;

import com.parking.system.dto.DashboardSummary;
import com.parking.system.entity.ParkingSlot;
import com.parking.system.repository.BookingRepository;
import com.parking.system.repository.ParkingSlotRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;
    private final BookingRepository bookingRepository;

    public ParkingSlotService(ParkingSlotRepository parkingSlotRepository, BookingRepository bookingRepository) {
        this.parkingSlotRepository = parkingSlotRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<ParkingSlot> getAllSlots() {
        return parkingSlotRepository.findAll();
    }

    public List<ParkingSlot> getAvailableSlots() {
        return parkingSlotRepository.findByStatusIgnoreCase("Available");
    }

    public ParkingSlot getSlotById(Long id) {
        return parkingSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Parking slot not found with ID: " + id));
    }

    public ParkingSlot createSlot(ParkingSlot slot) {
        validateSlotFields(slot);

        String normalizedSlotNumber = slot.getSlotNumber().trim().toUpperCase();
        if (parkingSlotRepository.findBySlotNumberIgnoreCase(normalizedSlotNumber).isPresent()) {
            throw new IllegalArgumentException("Slot number " + normalizedSlotNumber + " already exists.");
        }

        slot.setSlotNumber(normalizedSlotNumber);
        slot.setVehicleType(slot.getVehicleType().trim());
        slot.setLocation(slot.getLocation().trim());
        slot.setStatus(normalizeStatus(slot.getStatus()));

        return parkingSlotRepository.save(slot);
    }

    public ParkingSlot updateSlot(Long id, ParkingSlot updatedSlot) {
        ParkingSlot existingSlot = getSlotById(id);
        validateSlotFields(updatedSlot);

        String normalizedSlotNumber = updatedSlot.getSlotNumber().trim().toUpperCase();
        parkingSlotRepository.findBySlotNumberIgnoreCase(normalizedSlotNumber)
                .ifPresent(found -> {
                    if (!found.getId().equals(id)) {
                        throw new IllegalArgumentException("Slot number " + normalizedSlotNumber + " already exists.");
                    }
                });

        existingSlot.setSlotNumber(normalizedSlotNumber);
        existingSlot.setVehicleType(updatedSlot.getVehicleType().trim());
        existingSlot.setLocation(updatedSlot.getLocation().trim());
        if (updatedSlot.getStatus() != null && !updatedSlot.getStatus().isBlank()) {
            existingSlot.setStatus(normalizeStatus(updatedSlot.getStatus()));
        }

        return parkingSlotRepository.save(existingSlot);
    }

    public void deleteSlot(Long id) {
        ParkingSlot existingSlot = getSlotById(id);
        if (bookingRepository.existsByParkingSlotId(id)) {
            throw new IllegalStateException(
                    "Cannot delete slot " + existingSlot.getSlotNumber()
                            + " because it has an active booking. Cancel the booking first.");
        }
        parkingSlotRepository.delete(existingSlot);
    }

    public DashboardSummary getDashboardSummary() {
        long totalSlots = parkingSlotRepository.count();
        long availableSlots = parkingSlotRepository.countByStatusIgnoreCase("Available");
        long bookedSlots = parkingSlotRepository.countByStatusIgnoreCase("Booked");
        long totalBookings = bookingRepository.count();
        return new DashboardSummary(totalSlots, availableSlots, bookedSlots, totalBookings);
    }

    private void validateSlotFields(ParkingSlot slot) {
        if (slot.getSlotNumber() == null || slot.getSlotNumber().isBlank()) {
            throw new IllegalArgumentException("Slot number is required.");
        }
        if (slot.getVehicleType() == null || slot.getVehicleType().isBlank()) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        if (slot.getLocation() == null || slot.getLocation().isBlank()) {
            throw new IllegalArgumentException("Location or floor is required.");
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "Available";
        }
        if ("Booked".equalsIgnoreCase(status.trim())) {
            return "Booked";
        }
        if ("Available".equalsIgnoreCase(status.trim())) {
            return "Available";
        }
        throw new IllegalArgumentException("Status must be either Available or Booked.");
    }
}

package com.parking.system.service;

import com.parking.system.dto.BookingRequest;
import com.parking.system.entity.Booking;
import com.parking.system.entity.ParkingSlot;
import com.parking.system.repository.BookingRepository;
import com.parking.system.repository.ParkingSlotRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ParkingSlotRepository parkingSlotRepository;

    public BookingService(BookingRepository bookingRepository, ParkingSlotRepository parkingSlotRepository) {
        this.bookingRepository = bookingRepository;
        this.parkingSlotRepository = parkingSlotRepository;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByIdDesc();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + id));
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        validateBookingRequest(request);

        ParkingSlot slot = parkingSlotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Parking slot not found with ID: " + request.getSlotId()));

        if ("Booked".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException(
                    "Parking slot " + slot.getSlotNumber() + " is already booked.");
        }

        slot.setStatus("Booked");
        parkingSlotRepository.save(slot);

        Booking booking = new Booking();
        applyRequestToBooking(request, booking, slot);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking updateBooking(Long id, BookingRequest request) {
        validateBookingRequest(request);
        Booking existingBooking = getBookingById(id);

        ParkingSlot targetSlot = existingBooking.getParkingSlot();
        if (!targetSlot.getId().equals(request.getSlotId())) {
            ParkingSlot newSlot = parkingSlotRepository.findById(request.getSlotId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Parking slot not found with ID: " + request.getSlotId()));

            if ("Booked".equalsIgnoreCase(newSlot.getStatus())) {
                throw new IllegalStateException(
                        "Parking slot " + newSlot.getSlotNumber() + " is already booked.");
            }

            targetSlot.setStatus("Available");
            parkingSlotRepository.save(targetSlot);

            newSlot.setStatus("Booked");
            parkingSlotRepository.save(newSlot);
            targetSlot = newSlot;
        }

        applyRequestToBooking(request, existingBooking, targetSlot);
        return bookingRepository.save(existingBooking);
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking existingBooking = getBookingById(id);
        ParkingSlot slot = existingBooking.getParkingSlot();
        if (slot != null) {
            slot.setStatus("Available");
            parkingSlotRepository.save(slot);
        }
        bookingRepository.delete(existingBooking);
    }

    private void applyRequestToBooking(BookingRequest request, Booking booking, ParkingSlot slot) {
        booking.setCustomerName(request.getCustomerName().trim());
        booking.setVehicleNumber(request.getVehicleNumber().trim().toUpperCase());
        booking.setVehicleType(request.getVehicleType().trim());
        booking.setParkingSlot(slot);
        booking.setBookingDate(request.getBookingDate());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
    }

    private void validateBookingRequest(BookingRequest request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (request.getVehicleNumber() == null || request.getVehicleNumber().isBlank()) {
            throw new IllegalArgumentException("Vehicle number is required.");
        }
        if (request.getVehicleType() == null || request.getVehicleType().isBlank()) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        if (request.getSlotId() == null) {
            throw new IllegalArgumentException("Parking slot is required.");
        }
        if (request.getBookingDate() == null) {
            throw new IllegalArgumentException("Booking date is required.");
        }
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and end time are required.");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
    }
}

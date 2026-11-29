package com.parking.system;

import com.parking.system.dto.BookingRequest;
import com.parking.system.dto.DashboardSummary;
import com.parking.system.entity.Booking;
import com.parking.system.entity.ParkingSlot;
import com.parking.system.repository.BookingRepository;
import com.parking.system.repository.ParkingSlotRepository;
import com.parking.system.service.BookingService;
import com.parking.system.service.ParkingSlotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingSystemTests {

    @Mock
    private ParkingSlotRepository slotRepo;

    @Mock
    private BookingRepository bookingRepo;

    @InjectMocks
    private ParkingSlotService slotService;

    @InjectMocks
    private BookingService bookingService;

    private ParkingSlot slotA1;

    @BeforeEach
    void setUp() {
        slotA1 = new ParkingSlot("A01", "Car", "Ground Floor", "Available");
        slotA1.setId(1L);
    }

    @Test
    void testCreateSlotSuccess() {
        when(slotRepo.findBySlotNumberIgnoreCase("A01")).thenReturn(Optional.empty());
        when(slotRepo.save(any(ParkingSlot.class))).thenAnswer(i -> i.getArgument(0));

        ParkingSlot created = slotService.createSlot(new ParkingSlot("A01", "Car", "Ground Floor", "Available"));
        assertNotNull(created);
        assertEquals("A01", created.getSlotNumber());
        assertEquals("Available", created.getStatus());
    }

    @Test
    void testCreateDuplicateSlotThrowsException() {
        when(slotRepo.findBySlotNumberIgnoreCase("A01")).thenReturn(Optional.of(slotA1));

        assertThrows(IllegalArgumentException.class, () -> {
            slotService.createSlot(new ParkingSlot("A01", "Car", "Ground Floor", "Available"));
        });
    }

    @Test
    void testBookingSlotChangesStatusToBooked() {
        when(slotRepo.findById(1L)).thenReturn(Optional.of(slotA1));
        when(bookingRepo.save(any(Booking.class))).thenAnswer(i -> {
            Booking b = i.getArgument(0);
            b.setId(10L);
            return b;
        });

        BookingRequest req = new BookingRequest();
        req.setCustomerName("Alice");
        req.setVehicleNumber("KA-01-1234");
        req.setVehicleType("Car");
        req.setSlotId(1L);
        req.setBookingDate(LocalDate.now());
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));

        Booking booking = bookingService.createBooking(req);

        assertNotNull(booking);
        assertEquals("Booked", slotA1.getStatus());
        verify(slotRepo, times(1)).save(slotA1);
    }

    @Test
    void testBookingAlreadyBookedSlotThrowsException() {
        slotA1.setStatus("Booked");
        when(slotRepo.findById(1L)).thenReturn(Optional.of(slotA1));

        BookingRequest req = new BookingRequest();
        req.setCustomerName("Alice");
        req.setVehicleNumber("KA-01-1234");
        req.setVehicleType("Car");
        req.setSlotId(1L);
        req.setBookingDate(LocalDate.now());
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));

        assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(req);
        });
    }

    @Test
    void testCancelBookingMakesSlotAvailableAgain() {
        slotA1.setStatus("Booked");
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setParkingSlot(slotA1);

        when(bookingRepo.findById(10L)).thenReturn(Optional.of(booking));

        bookingService.deleteBooking(10L);

        assertEquals("Available", slotA1.getStatus());
        verify(slotRepo, times(1)).save(slotA1);
        verify(bookingRepo, times(1)).delete(booking);
    }

    @Test
    void testDeleteSlotWithActiveBookingThrowsException() {
        when(slotRepo.findById(1L)).thenReturn(Optional.of(slotA1));
        when(bookingRepo.existsByParkingSlotId(1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> {
            slotService.deleteSlot(1L);
        });
    }

    @Test
    void testDashboardSummary() {
        when(slotRepo.count()).thenReturn(5L);
        when(slotRepo.countByStatusIgnoreCase("Available")).thenReturn(3L);
        when(slotRepo.countByStatusIgnoreCase("Booked")).thenReturn(2L);
        when(bookingRepo.count()).thenReturn(2L);

        DashboardSummary summary = slotService.getDashboardSummary();
        assertEquals(5, summary.getTotalSlots());
        assertEquals(3, summary.getAvailableSlots());
        assertEquals(2, summary.getBookedSlots());
        assertEquals(2, summary.getTotalBookings());
    }
}

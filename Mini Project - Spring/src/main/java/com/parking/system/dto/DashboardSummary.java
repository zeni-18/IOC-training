package com.parking.system.dto;

public class DashboardSummary {

    private long totalSlots;
    private long availableSlots;
    private long bookedSlots;
    private long totalBookings;

    public DashboardSummary(long totalSlots, long availableSlots, long bookedSlots, long totalBookings) {
        this.totalSlots = totalSlots;
        this.availableSlots = availableSlots;
        this.bookedSlots = bookedSlots;
        this.totalBookings = totalBookings;
    }

    public long getTotalSlots() {
        return totalSlots;
    }

    public long getAvailableSlots() {
        return availableSlots;
    }

    public long getBookedSlots() {
        return bookedSlots;
    }

    public long getTotalBookings() {
        return totalBookings;
    }
}

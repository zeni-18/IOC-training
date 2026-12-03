import java.time.LocalDateTime;

class ParkingTicket {
    private int ticketId;
    private Vehicle vehicle;
    private LocalDateTime entryTime;

    ParkingTicket(int ticketId, Vehicle vehicle) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.entryTime = LocalDateTime.now();
    }

    int getTicketId() {
        return ticketId;
    }

    Vehicle getVehicle() {
        return vehicle;
    }

    LocalDateTime getEntryTime() {
        return entryTime;
    }
}

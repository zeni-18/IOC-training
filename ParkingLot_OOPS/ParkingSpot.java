class ParkingSpot {
    private int spotNumber;
    private String spotType;
    private boolean occupied;

    ParkingSpot(int spotNumber, String spotType) {
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.occupied = false;
    }

    boolean parkVehicle(Vehicle vehicle) {
        if (occupied || !spotType.equals(vehicle.getVehicleType())) {
            return false;
        }

        occupied = true;
        return true;
    }

    void removeVehicle() {
        occupied = false;
    }

    int getSpotNumber() {
        return spotNumber;
    }

    boolean isOccupied() {
        return occupied;
    }
}

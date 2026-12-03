import java.util.ArrayList;

class ParkingLot {
    private ArrayList<ParkingSpot> spots = new ArrayList<>();

    ParkingLot() {
        spots.add(new ParkingSpot(1, "CAR"));
        spots.add(new ParkingSpot(2, "CAR"));
        spots.add(new ParkingSpot(3, "BIKE"));
        spots.add(new ParkingSpot(4, "BIKE"));
    }

    void parkVehicle(Vehicle vehicle) {
        for (ParkingSpot spot : spots) {
            if (spot.parkVehicle(vehicle)) {
                System.out.println(vehicle.getVehicleNumber()
                        + " parked at spot " + spot.getSpotNumber());
                return;
            }
        }

        System.out.println("No parking space available!");
    }

    void displayAvailableSpots() {
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied()) {
                System.out.println("Available spot: " + spot.getSpotNumber());
            }
        }
    }
}

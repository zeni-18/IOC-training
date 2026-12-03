public class Main {
    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot();

        Vehicle car = new Car("TN38AB1234");
        Vehicle bike = new Bike("TN38CD5678");

        parkingLot.parkVehicle(car);
        parkingLot.parkVehicle(bike);

        parkingLot.displayAvailableSpots();
    }
}

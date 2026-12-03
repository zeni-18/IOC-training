class Bike extends Vehicle {
    Bike(String vehicleNumber) {
        super(vehicleNumber);
    }

    @Override
    String getVehicleType() {
        return "BIKE";
    }
}

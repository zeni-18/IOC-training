class Car extends Vehicle {
    Car(String vehicleNumber) {
        super(vehicleNumber);
    }

    @Override
    String getVehicleType() {
        return "CAR";
    }
}

package org.example.parking.exception;

public class VehicleAlreadyParkedException extends RuntimeException {
    public VehicleAlreadyParkedException(String licensePlate) {
        super("Vehicle with license plate " + licensePlate + " is already parked");
    }
}

package org.example.parking.exception;

public class NoSlotAvailableException extends RuntimeException {
    public NoSlotAvailableException(String type) {
        super("No available slots for vehicle type: " + type);
    }
}

package org.example.parking.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record ParkingSessionDto (
        UUID sessionId,
        String licensePlate,
        String slotNumber,
        int levelNumber,
        LocalDateTime checkInTime
){
}

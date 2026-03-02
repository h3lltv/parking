package org.example.parking.model;

import org.example.parking.domain.enums.VehicleType;

import java.time.LocalDateTime;
import java.util.UUID;

public record CheckInResponse(
        UUID sessionId,
        String licensePlate,
        VehicleType vehicleType,
        String slotNumber,
        int level,
        LocalDateTime entryTime
) {}
package org.example.parking.model.request;

import org.example.parking.domain.enums.VehicleType;

public record CheckInRequest(
        String licensePlate,
        VehicleType vehicleType
) {}

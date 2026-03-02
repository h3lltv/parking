package org.example.parking.service.api.fee;

import org.example.parking.domain.enums.VehicleType;

import java.time.LocalDateTime;

public interface FeeStrategy {

    Long calculate(VehicleType type, LocalDateTime start, LocalDateTime end);

}
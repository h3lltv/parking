package org.example.parking.model;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingLot;

import java.util.List;
import java.util.UUID;

public record ParkingLotDto(
        UUID id,
        String name,
        List<ParkingLevel> levels
) {
}

package org.example.parking.model;

import org.example.parking.domain.ParkingLot;
import org.example.parking.domain.ParkingSlot;

import java.util.List;
import java.util.UUID;

public record ParkingLevelDto(
        UUID id,
        int levelNumber,
        List<ParkingSlotDto> slots
) {
}

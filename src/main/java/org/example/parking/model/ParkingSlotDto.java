package org.example.parking.model;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;

import java.util.UUID;

public record ParkingSlotDto(
        UUID id,
        String slotNumber,
        SlotType slotType,
        SlotStatus status,
        UUID levelId
) {
}

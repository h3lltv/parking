package org.example.parking.service.impl;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.service.api.ParkingSlotFactory;
import org.springframework.stereotype.Component;

@Component
public class DefaultParkingSlotFactory implements ParkingSlotFactory {

    @Override
    public ParkingSlot create(
            String slotNumber,
            SlotType slotType,
            ParkingLevel level
    ) {

        if (slotNumber == null || slotNumber.isBlank()) {
            throw new IllegalArgumentException("Slot number cannot be empty");
        }

        if (slotType == null) {
            throw new IllegalArgumentException("Slot type cannot be null");
        }

        if (level == null) {
            throw new IllegalArgumentException("Parking level cannot be null");
        }

        return ParkingSlot.builder()
                .slotNumber(slotNumber)
                .slotType(slotType)
                .status(SlotStatus.AVAILABLE)
                .level(level)
                .build();
    }
}

package org.example.parking.service.api;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.SlotType;

public interface ParkingSlotFactory {

    ParkingSlot create(
            String slotNumber,
            SlotType slotType,
            ParkingLevel level
    );

}

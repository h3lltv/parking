package org.example.parking.service.api;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingLot;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;

import java.util.UUID;

public interface ParkingLotAdminService {

    ParkingLot createParkingLot(String name);

    void deleteParkingLot(UUID lotId);

    ParkingLevel addLevel(UUID lotId, int levelNumber);

    void removeLevel(UUID levelId);

    ParkingSlot addSlot(UUID levelId, String slotNumber, SlotType slotType);

    void removeSlot(UUID slotId);

    ParkingSlot updateSlotStatus(UUID slotId, SlotStatus status);
}

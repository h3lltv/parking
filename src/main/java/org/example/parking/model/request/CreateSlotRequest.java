package org.example.parking.model.request;

import org.example.parking.domain.enums.SlotType;

public record CreateSlotRequest(
        String slotNumber,
        SlotType slotType
) {
}

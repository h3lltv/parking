package org.example.parking.model.request;

import org.example.parking.domain.enums.SlotStatus;

public record UpdateSlotStatusRequest(
        SlotStatus status
) {}

package org.example.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public record CheckOutResponse(
        UUID sessionId,
        String licensePlate,
        LocalDateTime entryTime,
        LocalDateTime exitTime,
        Duration totalDuration,
        Long totalFee
) {}

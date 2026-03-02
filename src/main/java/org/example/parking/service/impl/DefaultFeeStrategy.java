package org.example.parking.service.impl;

import org.example.parking.domain.enums.VehicleType;
import org.example.parking.service.api.fee.FeeStrategy;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Service
public class DefaultFeeStrategy implements FeeStrategy {

    private final Map<VehicleType, Long> rates = Map.of(
            VehicleType.MOTORCYCLE, 1L,
            VehicleType.CAR, 2L,
            VehicleType.TRUCK, 3L
    );

    @Override
    public Long calculate(VehicleType type, LocalDateTime start, LocalDateTime end) {

        if (type == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null");
        }

        Long rate = Optional.ofNullable(rates.get(type))
                .orElseThrow(() -> new IllegalArgumentException("No rate for vehicle type"));

        long hours = Duration.between(start, end).toHours();

        if (hours == 0) {
            hours = 1;
        }

        return rate * hours;
    }
}
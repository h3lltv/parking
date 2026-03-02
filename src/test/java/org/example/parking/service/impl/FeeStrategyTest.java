package org.example.parking.service.impl;

import org.example.parking.domain.enums.VehicleType;
import org.example.parking.service.api.fee.FeeStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class FeeStrategyTest {

    private FeeStrategy feeStrategy;

    @BeforeEach
    void setUp() {
        feeStrategy = new DefaultFeeStrategy();
    }

    @Test
    void shouldCalculateFeeForMotorcycle() {

        var end = LocalDateTime.now();
        var start = end.minusHours(3);

        Long fee = feeStrategy.calculate(VehicleType.MOTORCYCLE, start, end);

        assertThat(fee).isEqualTo(3); // 1 * 3 hours
    }

    @Test
    void shouldCalculateFeeForCar() {

        var end = LocalDateTime.now();
        var start = end.minusHours(2);

        Long fee = feeStrategy.calculate(VehicleType.CAR, start, end);

        assertThat(fee).isEqualTo(4); // 2 * 2 hours
    }

    @Test
    void shouldCalculateFeeForTruck() {

        var end = LocalDateTime.now();
        var start = end.minusHours(5);

        Long fee = feeStrategy.calculate(VehicleType.TRUCK, start, end);

        assertThat(fee).isEqualTo(15); // 3 * 5 hours
    }

    @Test
    void shouldChargeMinimumOneHour() {

        var end = LocalDateTime.now();
        var start = end.minusMinutes(20);

        Long fee = feeStrategy.calculate(VehicleType.CAR, start, end);

        assertThat(fee).isEqualTo(2); // 1 hour min time
    }

    @Test
    void shouldCalculateFeeForPartialHourRoundedDownToMinimumOne() {

        var end = LocalDateTime.now();
        var start = end.minusMinutes(59);

        Long fee = feeStrategy.calculate(VehicleType.MOTORCYCLE, start, end);

        assertThat(fee).isEqualTo(1);
    }

    @Test
    void shouldThrowExceptionForUnknownVehicleType() {

        var start = LocalDateTime.now();
        var end = start.plusHours(1);

        assertThatThrownBy(() ->
                feeStrategy.calculate(null, start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenRateNotConfigured() {

        var strategy = new DefaultFeeStrategy();

        var start = LocalDateTime.now();
        var end = start.plusHours(1);

        assertThatThrownBy(() ->
                strategy.calculate(VehicleType.valueOf("BUS"), start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
package org.example.parking.service.impl;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingSession;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.Vehicle;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.domain.enums.VehicleType;
import org.example.parking.exception.NotFoundException;
import org.example.parking.repository.ParkingSessionRepository;
import org.example.parking.repository.ParkingSlotRepository;
import org.example.parking.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

    @Mock
    private ParkingSlotRepository parkingSlotRepository;

    @Mock
    private ParkingSessionRepository sessionRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DefaultFeeStrategy feeStrategy;

    @InjectMocks
    private ParkingServiceImpl parkingService;


    private Vehicle vehicle;
    private ParkingSlot slot;
    private ParkingLevel level;

    @BeforeEach
    void setup() {

        parkingService.initStrategies();

        level = ParkingLevel.builder()
                .levelNumber(1)
                .build();

        slot = ParkingSlot.builder()
                .id(UUID.randomUUID())
                .slotNumber("A1")
                .slotType(SlotType.COMPACT)
                .status(SlotStatus.AVAILABLE)
                .level(level)
                .build();

        vehicle = Vehicle.builder()
                .id(UUID.randomUUID())
                .licensePlate("AA111AA")
                .vehicleType(VehicleType.CAR)
                .build();
    }


    @Test
    void shouldAllocateSlotForCar() {

        when(parkingSlotRepository.findAvailable(
                eq(List.of(SlotType.COMPACT, SlotType.LARGE))
        )).thenReturn(Optional.of(slot));

        ParkingSlot result = parkingService.allocateSlot(VehicleType.CAR);

        assertThat(result).isEqualTo(slot);
    }

    @Test
    void shouldCheckInVehicle() {

        when(vehicleRepository.findByLicensePlate(vehicle.getLicensePlate()))
                .thenReturn(Optional.of(vehicle));

        when(parkingSlotRepository.findAvailable(
                eq(List.of(SlotType.COMPACT, SlotType.LARGE))
        )).thenReturn(Optional.of(slot));

        when(sessionRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = parkingService.checkIn(
                vehicle.getLicensePlate(),
                vehicle.getVehicleType()
        );

        assertThat(response).isNotNull();
        assertThat(response.licensePlate()).isEqualTo(vehicle.getLicensePlate());
        assertThat(response.slotNumber()).isEqualTo(slot.getSlotNumber());

        assertThat(slot.getStatus()).isEqualTo(SlotStatus.OCCUPIED);

        verify(sessionRepository).save(any(ParkingSession.class));
    }

    @Test
    void shouldCreateVehicleIfNotExists() {

        when(vehicleRepository.findByLicensePlate("NEW123"))
                .thenReturn(Optional.empty());

        when(vehicleRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        when(parkingSlotRepository.findAvailable(
                eq(List.of(SlotType.COMPACT, SlotType.LARGE))
        )).thenReturn(Optional.of(slot));

        when(sessionRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        parkingService.checkIn("NEW123", VehicleType.CAR);

        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void shouldCalculateFeeOnCheckout() {

        var entry = LocalDateTime.now().minusHours(2);

        var session = ParkingSession.builder()
                .id(UUID.randomUUID())
                .vehicle(vehicle)
                .slot(slot)
                .checkInTime(entry)
                .active(true)
                .build();

        when(sessionRepository
                .findByVehicleLicensePlateAndActiveTrue(vehicle.getLicensePlate()))
                .thenReturn(Optional.of(session));

        when(feeStrategy.calculate(any(), any(), any()))
                .thenReturn(400L);

        var response = parkingService.checkOut(vehicle.getLicensePlate());

        assertThat(response.totalFee()).isEqualTo(400);

        assertThat(session.isActive()).isFalse();
        assertThat(slot.getStatus()).isEqualTo(SlotStatus.AVAILABLE);
    }

    @Test
    void shouldThrowIfNoSlotAvailable() {

        when(parkingSlotRepository.findAvailable(
                eq(List.of(SlotType.COMPACT, SlotType.LARGE))
        )).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                parkingService.allocateSlot(VehicleType.CAR)
        ).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowIfNoActiveSession() {

        when(sessionRepository
                .findByVehicleLicensePlateAndActiveTrue(vehicle.getLicensePlate()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                parkingService.checkOut(vehicle.getLicensePlate())
        ).isInstanceOf(NotFoundException.class);
    }

}
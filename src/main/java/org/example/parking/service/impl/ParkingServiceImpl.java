package org.example.parking.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.parking.domain.ParkingSession;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.Vehicle;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.domain.enums.VehicleType;
import org.example.parking.exception.NoSlotAvailableException;
import org.example.parking.exception.NotFoundException;
import org.example.parking.exception.VehicleAlreadyParkedException;
import org.example.parking.model.CheckInResponse;
import org.example.parking.model.CheckOutResponse;
import org.example.parking.repository.ParkingSessionRepository;
import org.example.parking.repository.ParkingSlotRepository;
import org.example.parking.repository.VehicleRepository;
import org.example.parking.service.api.ParkingService;
import org.example.parking.service.api.fee.FeeStrategy;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class ParkingServiceImpl implements ParkingService {

    private static final Map<VehicleType, List<SlotType>> SLOT_PRIORITY = Map.of(
            VehicleType.MOTORCYCLE, List.of(
                    SlotType.MOTORCYCLE,
                    SlotType.COMPACT,
                    SlotType.LARGE
            ),
            VehicleType.CAR, List.of(
                    SlotType.COMPACT,
                    SlotType.LARGE
            ),
            VehicleType.TRUCK, List.of(
                    SlotType.LARGE
            )
    );

    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingSessionRepository sessionRepository;
    private final VehicleRepository vehicleRepository;
    private final FeeStrategy feeStrategy;

    private final Map<VehicleType, Function<VehicleType, ParkingSlot>> parkingStrategies = new EnumMap<>(VehicleType.class);

    @PostConstruct
    void initStrategies() {
        for (var vehicleType : VehicleType.values()) {
            parkingStrategies.put(vehicleType, type -> {
                var compatibleSlotTypes = SLOT_PRIORITY.get(type);
                return parkingSlotRepository
                        .findAvailable(compatibleSlotTypes)
                        .orElseThrow(() -> new NoSlotAvailableException(type.name()));
            });
        }
    }

    public ParkingSlot allocateSlot(VehicleType vehicleType) {
        return parkingStrategies.get(vehicleType).apply(vehicleType);
    }

    @Override
    public CheckInResponse checkIn(String licensePlate, VehicleType vehicleType) {

        if (sessionRepository.existsByVehicleLicensePlateAndActiveTrue(licensePlate)) {
            throw new VehicleAlreadyParkedException(licensePlate);
        }

        // Get or create vehicle
        var vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> vehicleRepository.save(
                        Vehicle.builder()
                                .licensePlate(licensePlate)
                                .vehicleType(vehicleType)
                                .build()
                ));

        // Allocate a suitable slot
        var slot = allocateSlot(vehicleType);
        slot.setStatus(SlotStatus.OCCUPIED);

        parkingSlotRepository.save(slot);

        // Create parking session
        var entryTime = LocalDateTime.now();
        var session = ParkingSession.builder()
                .vehicle(vehicle)
                .slot(slot)
                .checkInTime(entryTime)
                .active(true)
                .build();

        sessionRepository.save(session);

        return new CheckInResponse(
                session.getId(),
                vehicle.getLicensePlate(),
                vehicle.getVehicleType(),
                slot.getSlotNumber(),
                slot.getLevel().getLevelNumber(),
                entryTime
        );
    }

    @Override
    public CheckOutResponse checkOut(String licensePlate) {
        var session = sessionRepository
                .findByVehicleLicensePlateAndActiveTrue(licensePlate)
                .orElseThrow(() -> new NotFoundException("Active parking session not found"));

        var exitTime = LocalDateTime.now();
        long fee = feeStrategy.calculate(session.getVehicle().getVehicleType(), session.getCheckInTime(), exitTime);

        session.setCheckOutTime(exitTime);
        session.setTotalFee(fee);
        session.setActive(false);

        sessionRepository.save(session);

        var slot = session.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);

        parkingSlotRepository.save(slot);

        return new CheckOutResponse(
                session.getId(),
                session.getVehicle().getLicensePlate(),
                session.getCheckInTime(),
                exitTime,
                Duration.between(session.getCheckInTime(), exitTime),
                fee
        );
    }

    @Override
    public List<ParkingSession> getActiveSessions() {
        return sessionRepository.findAllByActiveTrue();
    }

    @Override
    public List<ParkingSlot> getAvailableSlots() {
        return parkingSlotRepository.findAllAvailable();
    }
}
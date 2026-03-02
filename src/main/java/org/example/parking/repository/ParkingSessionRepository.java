package org.example.parking.repository;

import org.example.parking.domain.ParkingLot;
import org.example.parking.domain.ParkingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParkingSessionRepository extends JpaRepository<ParkingSession, UUID> {

    Optional<ParkingSession> findByVehicleLicensePlateAndActiveTrue(String licensePlate);
    List<ParkingSession> findAllByActiveTrue();
    Boolean existsByVehicleLicensePlateAndActiveTrue(String licensePlate);

}

package org.example.parking.repository;

import org.example.parking.domain.ParkingFee;
import org.example.parking.domain.ParkingLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ParkingLevelRepository extends JpaRepository<ParkingLevel, UUID> {
}

package org.example.parking.repository;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ParkingLotRepository extends JpaRepository<ParkingLot, UUID> {

    boolean existsByName(String name);

}

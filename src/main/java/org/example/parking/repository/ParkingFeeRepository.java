package org.example.parking.repository;

import org.example.parking.domain.ParkingFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ParkingFeeRepository extends JpaRepository<ParkingFee, UUID> {
}

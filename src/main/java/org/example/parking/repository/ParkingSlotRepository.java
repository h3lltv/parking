package org.example.parking.repository;

import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingLot;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.SlotType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, UUID> {

    boolean existsByLevelAndSlotNumber(ParkingLevel level, String slotNumber);


    @Query("""
            SELECT s
            FROM ParkingSlot s
            WHERE s.status = 'AVAILABLE'
            AND s.slotType IN :types
            ORDER BY s.level.levelNumber, s.slotNumber
            LIMIT 1
            """)
    Optional<ParkingSlot> findAvailable(
            List<SlotType> types
    );

    @Query("""
       SELECT s
       FROM ParkingSlot s
       WHERE s.status = 'AVAILABLE'
       ORDER BY s.level.levelNumber, s.slotNumber
       """)
    List<ParkingSlot> findAllAvailable();


}

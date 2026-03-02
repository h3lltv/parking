package org.example.parking.domain;

import jakarta.persistence.*;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.domain.enums.VehicleType;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "parking_fees")
public class ParkingFee {

    @Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    private SlotType slotType;

    @Column(nullable = false)
    private BigDecimal pricePerHour;
}

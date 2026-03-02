package org.example.parking.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.parking.model.ParkingSessionDto;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "parking_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSession {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id", nullable = false)
    private ParkingSlot slot;

    @Column(nullable = false)
    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private Long totalFee;

    @Column(nullable = false)
    private boolean active;

    public ParkingSessionDto toDto() {
        return new ParkingSessionDto(
                this.id,
                this.vehicle.getLicensePlate(),
                this.slot.getSlotNumber(),
                this.slot.getLevel().getLevelNumber(),
                this.checkInTime
        );
    }
}
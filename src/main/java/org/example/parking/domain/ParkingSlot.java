package org.example.parking.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.model.ParkingSlotDto;

import java.util.UUID;

@Entity
@Table(
        name = "parking_slots",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"level_id", "slot_number"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSlot {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String slotNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotType slotType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", nullable = false)
    private ParkingLevel level;

    public ParkingSlotDto toDto() {
        return new ParkingSlotDto(
                this.id,
                this.slotNumber,
                this.slotType,
                this.status,
                this.level.getId()
        );
    }
}
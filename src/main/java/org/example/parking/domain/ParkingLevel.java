package org.example.parking.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.example.parking.model.ParkingLevelDto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "parking_levels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingLevel {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private int levelNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    @Builder.Default
    @OneToMany(mappedBy = "level", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParkingSlot> slots = new ArrayList<>();

    public ParkingLevelDto toDto() {
        return new ParkingLevelDto(
                this.id,
                this.levelNumber,
                this.slots.stream().map(ParkingSlot::toDto).toList()
        );
    }
}
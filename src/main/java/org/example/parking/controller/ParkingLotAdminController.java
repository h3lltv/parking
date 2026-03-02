package org.example.parking.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.parking.model.ParkingLevelDto;
import org.example.parking.model.ParkingLotDto;
import org.example.parking.model.ParkingSlotDto;
import org.example.parking.model.request.CreateLevelRequest;
import org.example.parking.model.request.CreateParkingLotRequest;
import org.example.parking.model.request.CreateSlotRequest;
import org.example.parking.model.request.UpdateSlotStatusRequest;
import org.example.parking.service.api.ParkingLotAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/parking-lots")
@RequiredArgsConstructor
//@RolesAllowed("ADMIN")
public class ParkingLotAdminController {

    private final ParkingLotAdminService adminService;

    @PostMapping
    public ResponseEntity<ParkingLotDto> createLot(@RequestBody CreateParkingLotRequest request) {

        return ResponseEntity.ok(adminService.createParkingLot(request.name()).toDto());
    }

    @DeleteMapping("/{lotId}")
    public ResponseEntity<Void> deleteLot(@PathVariable UUID lotId) {
        adminService.deleteParkingLot(lotId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{lotId}/levels")
    public ResponseEntity<ParkingLevelDto> addLevel(
            @PathVariable UUID lotId,
            @RequestBody CreateLevelRequest request
    ) {
        return ResponseEntity.ok(adminService.addLevel(lotId, request.levelNumber()).toDto());
    }

    @DeleteMapping("/levels/{levelId}")
    public ResponseEntity<Void> deleteLevel(@PathVariable UUID levelId) {
        adminService.removeLevel(levelId);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/levels/{levelId}/slots")
    public ResponseEntity<ParkingSlotDto> addSlot(
            @PathVariable UUID levelId,
            @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.ok(adminService.addSlot(levelId, request.slotNumber(), request.slotType()).toDto());
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<Void> deleteSlot(@PathVariable UUID slotId) {
        adminService.removeSlot(slotId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/slots/{slotId}/status")
    public ResponseEntity<ParkingSlotDto> updateSlotStatus(
            @PathVariable UUID slotId,
            @RequestBody UpdateSlotStatusRequest request
    ) {
        return ResponseEntity.ok(adminService.updateSlotStatus(slotId, request.status()).toDto());
    }
}

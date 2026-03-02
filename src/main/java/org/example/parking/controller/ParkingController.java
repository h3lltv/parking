package org.example.parking.controller;

import lombok.RequiredArgsConstructor;
import org.example.parking.domain.ParkingSession;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.model.CheckInResponse;
import org.example.parking.model.CheckOutResponse;
import org.example.parking.model.ParkingSessionDto;
import org.example.parking.model.ParkingSlotDto;
import org.example.parking.model.request.CheckInRequest;
import org.example.parking.service.api.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingService parkingService;


    @PostMapping("/check-in")
    public ResponseEntity<CheckInResponse> checkIn(@RequestBody CheckInRequest request) {

        var response = parkingService.checkIn(request.licensePlate(), request.vehicleType());
        return ResponseEntity.ok(response);
    }


    @PostMapping("/check-out/{licensePlate}")
    public ResponseEntity<CheckOutResponse> checkOut(@PathVariable String licensePlate) {

        var response = parkingService.checkOut(licensePlate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/slots/available")
    public ResponseEntity<List<ParkingSlotDto>> getAvailableSlots() {

        var slots = parkingService.getAvailableSlots()
                .stream()
                .map(ParkingSlot::toDto)
                .toList();

        return ResponseEntity.ok(slots);
    }


    @GetMapping("/sessions/active")
    public ResponseEntity<List<ParkingSessionDto>> getActiveSessions() {

        var sessions = parkingService.getActiveSessions()
                .stream()
                .map(ParkingSession::toDto)
                .toList();

        return ResponseEntity.ok(sessions);
    }
}

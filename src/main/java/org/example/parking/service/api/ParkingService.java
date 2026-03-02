package org.example.parking.service.api;

import org.example.parking.domain.ParkingSession;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.VehicleType;
import org.example.parking.model.CheckInResponse;
import org.example.parking.model.CheckOutResponse;

import java.util.List;

public interface ParkingService {

    CheckInResponse checkIn(String licensePlate, VehicleType vehicleType);
    CheckOutResponse checkOut(String licensePlate);
    List<ParkingSession> getActiveSessions();
    List<ParkingSlot> getAvailableSlots();

}

package org.example.parking.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.parking.domain.ParkingLevel;
import org.example.parking.domain.ParkingLot;
import org.example.parking.domain.ParkingSlot;
import org.example.parking.domain.enums.SlotStatus;
import org.example.parking.domain.enums.SlotType;
import org.example.parking.exception.AlreadyExistsException;
import org.example.parking.exception.NotFoundException;
import org.example.parking.repository.ParkingLevelRepository;
import org.example.parking.repository.ParkingLotRepository;
import org.example.parking.repository.ParkingSlotRepository;
import org.example.parking.service.api.ParkingLotAdminService;
import org.example.parking.service.api.ParkingSlotFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ParkingLotAdminServiceImpl implements ParkingLotAdminService {

    private final ParkingLotRepository lotRepository;
    private final ParkingLevelRepository levelRepository;
    private final ParkingSlotRepository slotRepository;
    private final ParkingSlotFactory slotFactory;

    @Override
    public ParkingLot createParkingLot(String name) {
        if (lotRepository.existsByName(name)) {
            throw new AlreadyExistsException("Parking lot with name '" + name + "' already exists");
        }

        var lot = ParkingLot.builder()
                .name(name)
                .build();

        return lotRepository.save(lot);
    }

    @Override
    public void deleteParkingLot(UUID lotId) {

        if (!lotRepository.existsById(lotId)) {
            throw new NotFoundException("Parking lot not found");
        }

        lotRepository.deleteById(lotId);
    }

    @Override
    public ParkingLevel addLevel(UUID lotId, int levelNumber) {

        var lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new NotFoundException("Parking lot not found"));

        var level = ParkingLevel.builder()
                .levelNumber(levelNumber)
                .parkingLot(lot)
                .build();

        return levelRepository.save(level);
    }

    @Override
    public void removeLevel(UUID levelId) {

        if (!levelRepository.existsById(levelId)) {
            throw new NotFoundException("Parking level not found");
        }

        levelRepository.deleteById(levelId);
    }

    @Override
    public ParkingSlot addSlot(UUID levelId, String slotNumber, SlotType slotType) {

        var level = levelRepository.findById(levelId)
                .orElseThrow(() -> new NotFoundException("Level not found"));

        if (slotRepository.existsByLevelAndSlotNumber(level, slotNumber)) {
            throw new AlreadyExistsException(
                    "Slot '" + slotNumber + "' already exists in this level"
            );
        }

        var slot = slotFactory.create(
                slotNumber,
                slotType,
                level
        );

        return slotRepository.save(slot);
    }

    @Override
    public void removeSlot(UUID slotId) {

        if (!slotRepository.existsById(slotId)) {
            throw new NotFoundException("Slot not found");
        }

        slotRepository.deleteById(slotId);
    }

    @Override
    public ParkingSlot updateSlotStatus(UUID slotId, SlotStatus status) {

        var slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        slot.setStatus(status);

        return slotRepository.save(slot);
    }
}

package org.example.parking.service.impl;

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
import org.example.parking.service.api.ParkingSlotFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ParkingLotAdminServiceTest {

    private ParkingLotRepository lotRepository;
    private ParkingLevelRepository levelRepository;
    private ParkingSlotRepository slotRepository;
    private ParkingSlotFactory slotFactory;
    private ParkingLotAdminServiceImpl service;

    @BeforeEach
    void setUp() {
        lotRepository = mock(ParkingLotRepository.class);
        levelRepository = mock(ParkingLevelRepository.class);
        slotRepository = mock(ParkingSlotRepository.class);
        slotFactory = mock(ParkingSlotFactory.class);

        service = new ParkingLotAdminServiceImpl(
                lotRepository,
                levelRepository,
                slotRepository,
                slotFactory
        );
    }

    @Test
    void createParkingLot_shouldSaveLot_whenNameIsUnique() {
        String name = "Central Lot";
        when(lotRepository.existsByName(name)).thenReturn(false);

        ParkingLot savedLot = ParkingLot.builder().id(UUID.randomUUID()).name(name).build();
        when(lotRepository.save(any(ParkingLot.class))).thenReturn(savedLot);

        ParkingLot result = service.createParkingLot(name);

        assertEquals(name, result.getName());
        verify(lotRepository).save(any(ParkingLot.class));
    }

    @Test
    void createParkingLot_shouldThrowAlreadyExists_whenNameDuplicate() {
        String name = "Central Lot";
        when(lotRepository.existsByName(name)).thenReturn(true);

        AlreadyExistsException ex = assertThrows(AlreadyExistsException.class,
                () -> service.createParkingLot(name));

        assertEquals("Parking lot with name 'Central Lot' already exists", ex.getMessage());
        verify(lotRepository, never()).save(any());
    }

    @Test
    void deleteParkingLot_shouldDelete_whenExists() {
        UUID lotId = UUID.randomUUID();
        when(lotRepository.existsById(lotId)).thenReturn(true);

        service.deleteParkingLot(lotId);

        verify(lotRepository).deleteById(lotId);
    }

    @Test
    void deleteParkingLot_shouldThrowNotFound_whenNotExists() {
        UUID lotId = UUID.randomUUID();
        when(lotRepository.existsById(lotId)).thenReturn(false);

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.deleteParkingLot(lotId));

        assertEquals("Parking lot not found", ex.getMessage());
    }

    @Test
    void addLevel_shouldSaveLevel_whenLotExists() {
        UUID lotId = UUID.randomUUID();
        ParkingLot lot = ParkingLot.builder().id(lotId).name("Lot A").build();
        when(lotRepository.findById(lotId)).thenReturn(Optional.of(lot));

        ParkingLevel savedLevel = ParkingLevel.builder()
                .id(UUID.randomUUID())
                .levelNumber(1)
                .parkingLot(lot)
                .build();
        when(levelRepository.save(any())).thenReturn(savedLevel);

        ParkingLevel result = service.addLevel(lotId, 1);

        assertEquals(1, result.getLevelNumber());
        assertEquals(lot, result.getParkingLot());
        verify(levelRepository).save(any());
    }

    @Test
    void addLevel_shouldThrowNotFound_whenLotMissing() {
        UUID lotId = UUID.randomUUID();
        when(lotRepository.findById(lotId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.addLevel(lotId, 1));

        assertEquals("Parking lot not found", ex.getMessage());
    }

    @Test
    void removeLevel_shouldDelete_whenExists() {
        UUID levelId = UUID.randomUUID();
        when(levelRepository.existsById(levelId)).thenReturn(true);

        service.removeLevel(levelId);

        verify(levelRepository).deleteById(levelId);
    }

    @Test
    void removeLevel_shouldThrowNotFound_whenMissing() {
        UUID levelId = UUID.randomUUID();
        when(levelRepository.existsById(levelId)).thenReturn(false);

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.removeLevel(levelId));

        assertEquals("Parking level not found", ex.getMessage());
    }

    @Test
    void addSlot_shouldSaveSlot_whenLevelExists() {
        UUID levelId = UUID.randomUUID();
        ParkingLevel level = ParkingLevel.builder().id(levelId).levelNumber(1).build();
        when(levelRepository.findById(levelId)).thenReturn(Optional.of(level));

        ParkingSlot slot = ParkingSlot.builder()
                .id(UUID.randomUUID())
                .slotNumber("A1")
                .slotType(SlotType.COMPACT)
                .status(SlotStatus.AVAILABLE)
                .level(level)
                .build();
        when(slotFactory.create("A1", SlotType.COMPACT, level)).thenReturn(slot);
        when(slotRepository.save(slot)).thenReturn(slot);

        ParkingSlot result = service.addSlot(levelId, "A1", SlotType.COMPACT);

        assertEquals("A1", result.getSlotNumber());
        assertEquals(SlotType.COMPACT, result.getSlotType());
        verify(slotRepository).save(slot);
    }

    @Test
    void addSlot_shouldThrowNotFound_whenLevelMissing() {
        UUID levelId = UUID.randomUUID();
        when(levelRepository.findById(levelId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.addSlot(levelId, "A1", SlotType.COMPACT));

        assertEquals("Level not found", ex.getMessage());
    }

    @Test
    void removeSlot_shouldDelete_whenExists() {
        UUID slotId = UUID.randomUUID();
        when(slotRepository.existsById(slotId)).thenReturn(true);

        service.removeSlot(slotId);

        verify(slotRepository).deleteById(slotId);
    }

    @Test
    void removeSlot_shouldThrowNotFound_whenMissing() {
        UUID slotId = UUID.randomUUID();
        when(slotRepository.existsById(slotId)).thenReturn(false);

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.removeSlot(slotId));

        assertEquals("Slot not found", ex.getMessage());
    }

    @Test
    void updateSlotStatus_shouldChangeStatus_whenSlotExists() {
        UUID slotId = UUID.randomUUID();
        ParkingSlot slot = ParkingSlot.builder()
                .id(slotId)
                .status(SlotStatus.AVAILABLE)
                .build();
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(slot));
        when(slotRepository.save(slot)).thenReturn(slot);

        ParkingSlot result = service.updateSlotStatus(slotId, SlotStatus.OUT_OF_SERVICE);

        assertEquals(SlotStatus.OUT_OF_SERVICE, result.getStatus());
        verify(slotRepository).save(slot);
    }

    @Test
    void updateSlotStatus_shouldThrowNotFound_whenMissing() {
        UUID slotId = UUID.randomUUID();
        when(slotRepository.findById(slotId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.updateSlotStatus(slotId, SlotStatus.OUT_OF_SERVICE));

        assertEquals("Slot not found", ex.getMessage());
    }
}

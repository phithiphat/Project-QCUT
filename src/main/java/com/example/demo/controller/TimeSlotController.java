package com.example.demo.controller;

import com.example.demo.model.Barber;
import com.example.demo.model.TimeSlot;
import com.example.demo.service.BarberService;
import com.example.demo.service.TimeSlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/time-slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;
    private final BarberService barberService;

    public TimeSlotController(TimeSlotService timeSlotService, BarberService barberService) {
        this.timeSlotService = timeSlotService;
        this.barberService = barberService;
    }

    @GetMapping
    public List<TimeSlot> getAllTimeSlots() {
        return timeSlotService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeSlot> getTimeSlotById(@PathVariable Long id) {
        return timeSlotService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'BARBER')")
    public ResponseEntity<TimeSlot> createTimeSlot(@RequestBody TimeSlot timeSlot) {
        // In a real application, you'd want to validate that the barber exists
        // and that the time slot doesn't overlap with existing ones for that barber.
        return ResponseEntity.ok(timeSlotService.save(timeSlot));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'BARBER')")
    public ResponseEntity<TimeSlot> updateTimeSlot(@PathVariable Long id, @RequestBody TimeSlot timeSlot) {
        return timeSlotService.findById(id)
                .map(existingTimeSlot -> {
                    existingTimeSlot.setBarber(timeSlot.getBarber());
                    existingTimeSlot.setStartTime(timeSlot.getStartTime());
                    existingTimeSlot.setEndTime(timeSlot.getEndTime());
                    existingTimeSlot.setIsAvailable(timeSlot.getIsAvailable());
                    return ResponseEntity.ok(timeSlotService.save(existingTimeSlot));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'BARBER')")
    public ResponseEntity<?> deleteTimeSlot(@PathVariable Long id) {
        return timeSlotService.findById(id)
                .map(timeSlot -> {
                    timeSlotService.deleteById(id);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Search functionality
    @GetMapping("/search")
    public List<TimeSlot> searchAvailableTimeSlots(
            @RequestParam(required = false) Long barberId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Barber barber = null;
        if (barberId != null) {
            barber = barberService.findById(barberId).orElse(null);
        }
        return timeSlotService.findAvailableTimeSlots(barber, startTime, endTime);
    }

    @PutMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'BARBER')")
    public ResponseEntity<TimeSlot> updateTimeSlotAvailability(@PathVariable Long id, @RequestParam Boolean isAvailable) {
        return timeSlotService.updateTimeSlotAvailability(id, isAvailable)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

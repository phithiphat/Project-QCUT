package com.example.demo.service;

import com.example.demo.model.Barber;
import com.example.demo.model.TimeSlot;
import com.example.demo.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository) {
        this.timeSlotRepository = timeSlotRepository;
    }

    public List<TimeSlot> findAll() {
        return timeSlotRepository.findAll();
    }

    public Optional<TimeSlot> findById(Long id) {
        return timeSlotRepository.findById(id);
    }

    public TimeSlot save(TimeSlot timeSlot) {
        return timeSlotRepository.save(timeSlot);
    }

    public void deleteById(Long id) {
        timeSlotRepository.deleteById(id);
    }

    public List<TimeSlot> findAvailableTimeSlots(Barber barber, LocalDateTime startTime, LocalDateTime endTime) {
        if (barber != null && startTime != null && endTime != null) {
            return timeSlotRepository.findByBarberAndStartTimeAfterAndEndTimeBeforeAndIsAvailableTrue(barber, startTime, endTime);
        } else if (barber != null) {
            return timeSlotRepository.findByBarberAndIsAvailableTrue(barber);
        } else if (startTime != null && endTime != null) {
            return timeSlotRepository.findByStartTimeAfterAndEndTimeBeforeAndIsAvailableTrue(startTime, endTime);
        } else {
            return timeSlotRepository.findByIsAvailableTrue();
        }
    }

    public Optional<TimeSlot> updateTimeSlotAvailability(Long timeSlotId, Boolean isAvailable) {
        return timeSlotRepository.findById(timeSlotId)
                .map(timeSlot -> {
                    timeSlot.setIsAvailable(isAvailable);
                    return timeSlotRepository.save(timeSlot);
                });
    }
}

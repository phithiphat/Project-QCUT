package com.example.demo.repository;

import com.example.demo.model.Barber;
import com.example.demo.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByBarberAndStartTimeAfterAndEndTimeBeforeAndIsAvailableTrue(
            Barber barber, LocalDateTime startTime, LocalDateTime endTime);

    List<TimeSlot> findByBarberAndIsAvailableTrue(Barber barber);

    List<TimeSlot> findByStartTimeAfterAndEndTimeBeforeAndIsAvailableTrue(
            LocalDateTime startTime, LocalDateTime endTime);

    List<TimeSlot> findByIsAvailableTrue();
}

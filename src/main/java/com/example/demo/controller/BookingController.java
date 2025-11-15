package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.BarberService;
import com.example.demo.service.BookingService;
import com.example.demo.service.ServiceService;
import com.example.demo.service.TimeSlotService;
import com.example.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;
    private final BarberService barberService;
    private final ServiceService serviceService;
    private final TimeSlotService timeSlotService;

    public BookingController(BookingService bookingService, UserService userService,
                             BarberService barberService, ServiceService serviceService,
                             TimeSlotService timeSlotService) {
        this.bookingService = bookingService;
        this.userService = userService;
        this.barberService = barberService;
        this.serviceService = serviceService;
        this.timeSlotService = timeSlotService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'SHOP_OWNER', 'BARBER')")
    public List<Booking> getAllBookings() {
        return bookingService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'SHOP_OWNER', 'BARBER')")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        return bookingService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createBooking(@RequestParam Long barberId,
                                           @RequestParam Long serviceId,
                                           @RequestParam Long timeSlotId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User customer = (User) userService.loadUserByUsername(currentUsername);

        Optional<Barber> barberOptional = barberService.findById(barberId);
        Optional<Service> serviceOptional = serviceService.findById(serviceId);
        Optional<TimeSlot> timeSlotOptional = timeSlotService.findById(timeSlotId);

        if (barberOptional.isEmpty() || serviceOptional.isEmpty() || timeSlotOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid barber, service, or time slot ID.");
        }

        Barber barber = barberOptional.get();
        Service service = serviceOptional.get();
        TimeSlot timeSlot = timeSlotOptional.get();

        if (!timeSlot.getIsAvailable() || !timeSlot.getBarber().getId().equals(barber.getId())) {
            return ResponseEntity.badRequest().body("Time slot is not available or does not belong to the selected barber.");
        }

        Booking booking = Booking.builder()
                .customer(customer)
                .barber(barber)
                .service(service)
                .timeSlot(timeSlot)
                .bookingTime(LocalDateTime.now())
                .status(BookingStatus.PENDING)
                .build();

        timeSlot.setIsAvailable(false); // Mark time slot as unavailable
        timeSlotService.save(timeSlot);

        return ResponseEntity.ok(bookingService.save(booking));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'BARBER')")
    public ResponseEntity<Booking> updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        return bookingService.updateBookingStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

package com.example.demo.controller;

import com.example.demo.model.Barber;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.service.BarberService;
import com.example.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/barbers")
public class BarberController {

    private final BarberService barberService;
    private final UserService userService;

    public BarberController(BarberService barberService, UserService userService) {
        this.barberService = barberService;
        this.userService = userService;
    }

    @GetMapping
    public List<Barber> getAllBarbers() {
        return barberService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Barber> getBarberById(@PathVariable Long id) {
        return barberService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SHOP_OWNER')")
    public ResponseEntity<Barber> createBarber(@RequestBody Barber barber) {
        // In a real application, you'd likely associate the barber with an existing user
        // or create a new user with BARBER role. For simplicity, we'll assume the user
        // object in the barber request already exists or is created elsewhere.
        // Here, we'll just save the barber.
        return ResponseEntity.ok(barberService.save(barber));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SHOP_OWNER')")
    public ResponseEntity<Barber> updateBarber(@PathVariable Long id, @RequestBody Barber barber) {
        return barberService.findById(id)
                .map(existingBarber -> {
                    existingBarber.setName(barber.getName());
                    existingBarber.setUser(barber.getUser()); // This might need more complex logic
                    return ResponseEntity.ok(barberService.save(existingBarber));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SHOP_OWNER')")
    public ResponseEntity<?> deleteBarber(@PathVariable Long id) {
        return barberService.findById(id)
                .map(barber -> {
                    barberService.deleteById(id);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

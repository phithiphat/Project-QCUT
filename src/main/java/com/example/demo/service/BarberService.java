package com.example.demo.service;

import com.example.demo.model.Barber;
import com.example.demo.repository.BarberRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BarberService {

    private final BarberRepository barberRepository;

    public BarberService(BarberRepository barberRepository) {
        this.barberRepository = barberRepository;
    }

    public List<Barber> findAll() {
        return barberRepository.findAll();
    }

    public Optional<Barber> findById(Long id) {
        return barberRepository.findById(id);
    }

    public Barber save(Barber barber) {
        return barberRepository.save(barber);
    }

    public void deleteById(Long id) {
        barberRepository.deleteById(id);
    }
}

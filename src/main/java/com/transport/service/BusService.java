package com.transport.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.transport.entity.Bus;
import com.transport.entity.ReservationStatus;
import com.transport.repository.BusRepository;
import com.transport.repository.ReservationRepository;

@Service
public class BusService {
    @Autowired
    private BusRepository busRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    public List<Bus> findAll() { return busRepository.findAll(); }
    public Bus findById(Long id) { return busRepository.findById(id).orElse(null); }
    public Bus save(Bus bus) { return busRepository.save(bus); }
    public void deleteById(Long id) { busRepository.deleteById(id); }

    public List<Bus> findAllWithDisponibilites(LocalDate date) {
        return findAll();
    }

    public int getPlacesDisponibles(Bus bus, LocalDate date) {
        int placesReservees = reservationRepository.countByBusAndDateAndStatusNot(
            bus,
            date,
            ReservationStatus.CANCELLED
        );
        return Math.max(0, bus.getCapacite() - placesReservees);
    }
}

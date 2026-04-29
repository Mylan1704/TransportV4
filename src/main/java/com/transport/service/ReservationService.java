package com.transport.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transport.entity.Reservation;
import com.transport.entity.ReservationStatus;
import com.transport.entity.User;
import com.transport.repository.ReservationRepository;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;

    public List<Reservation> findByUserOrderByDateDesc(User user) {
        return reservationRepository.findByUserOrderByDateDesc(user);
    }

    public List<Reservation> findByUser(User user) {
        return reservationRepository.findByUser(user);
    }

    public List<Reservation> findByUserAndStatusNot(User user, ReservationStatus status) {
        try {
            return reservationRepository.findByUserAndStatusNotOrderByDateDesc(user, status);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    public List<Reservation> findCancelledReservationsByUser(User user) {
        if (user == null) return new ArrayList<>();
        return reservationRepository.findByUserAndStatus(user, ReservationStatus.CANCELLED);
    }

    public List<Reservation> findActiveReservationsByUser(User user) {
        if (user == null) return new ArrayList<>();
        return reservationRepository.findByUserAndStatusNot(user, ReservationStatus.CANCELLED);
    }

    public List<Reservation> findAllActive() {
        return reservationRepository.findAll().stream()
            .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
            .collect(Collectors.toList());
    }
    
    public long countAllReservations() {
        return reservationRepository.count();
    }

    public boolean hasReservationForDate(User user, LocalDate date) {
        return reservationRepository.existsByUserAndDateAndStatusNot(user, date, ReservationStatus.CANCELLED);
    }

    @Transactional
    public Reservation save(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void annulerReservation(Long reservationId) {
        Reservation reservation = findById(reservationId);
        if (reservation != null && reservation.getStatus().isCancellable()) {
            reservation.setStatus(ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);
        }
    }

    @Transactional
    public void deleteById(Long id) {
        Reservation reservation = findById(id);
        if (reservation != null) {
            reservationRepository.deleteById(id);
        }
    }

    public List<Reservation> findByStatus(ReservationStatus status) {
        return reservationRepository.findAll().stream()
            .filter(r -> r.getStatus() == status)
            .collect(Collectors.toList());
    }

    public List<Reservation> findByDate(LocalDate date) {
        return reservationRepository.findAll().stream()
            .filter(r -> r.getDate().equals(date))
            .collect(Collectors.toList());
    }

    public List<Reservation> findByDateBetween(LocalDate startDate, LocalDate endDate) {
        return reservationRepository.findAll().stream()
            .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
            .collect(Collectors.toList());
    }

    @Transactional
    public void cancelReservation(Long id) {
        annulerReservation(id);
    }

    @Transactional
    public void confirmReservation(Long id) {
        Reservation reservation = findById(id);
        if (reservation != null && reservation.getStatus() == ReservationStatus.PENDING) {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation);
        }
    }
}

package com.transport.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transport.entity.Bus;
import com.transport.entity.Reservation;
import com.transport.entity.ReservationStatus;
import com.transport.entity.User;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUser(User user);
    List<Reservation> findByUserOrderByDateDesc(User user);
    List<Reservation> findByUserAndStatusNotOrderByDateDesc(User user, ReservationStatus status);
    boolean existsByUserAndDateAndStatusNot(User user, LocalDate date, ReservationStatus status);
    int countByBusAndDateAndStatusNot(Bus bus, LocalDate date, ReservationStatus status);
    int countByDateAndStatusNot(LocalDate date, ReservationStatus status);
    int countByDateBetweenAndStatusNot(LocalDate startDate, LocalDate endDate, ReservationStatus status);
    long countByBusAndStatusNot(Bus bus, ReservationStatus status);
    List<Reservation> findByUserAndStatus(User user, ReservationStatus status);
    List<Reservation> findByUserAndStatusNot(User user, ReservationStatus status);
}

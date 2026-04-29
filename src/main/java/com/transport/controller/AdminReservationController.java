package com.transport.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.transport.entity.Reservation;
import com.transport.entity.ReservationStatus;
import com.transport.service.ReservationService;

@Controller
@RequestMapping("/admin")
public class AdminReservationController {
    
    @Autowired
    private ReservationService reservationService;

    @GetMapping("/reservations")
    public String reservations(Model model) {
        try {
            List<Reservation> reservations = reservationService.findAll();
            if (reservations == null) {
                reservations = new ArrayList<>();
            }
            model.addAttribute("reservations", reservations);
            model.addAttribute("showAll", false);
            populateStats(model, reservations);
            return "admin/reservations";
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("ERREUR CRITIQUE dans AdminReservationController: " + e.getMessage());
            model.addAttribute("error", "Erreur lors du chargement des réservations: " + e.getMessage());
            model.addAttribute("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
            return "error/500";
        }
    }

    @GetMapping("/reservations/all")
    public String allReservations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            Model model) {

        List<Reservation> reservations = reservationService.findAll();

        if (status != null && !status.isEmpty()) {
            try {
                ReservationStatus reservationStatus = ReservationStatus.valueOf(status.toUpperCase());
                reservations = reservationService.findByStatus(reservationStatus);
            } catch (IllegalArgumentException ignored) {
                reservations = new ArrayList<>();
            }
        } else if (date != null && !date.isEmpty()) {
            reservations = reservationService.findByDate(LocalDate.parse(date));
        }

        model.addAttribute("reservations", reservations);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedDate", date);
        model.addAttribute("showAll", true);
        populateStats(model, reservations);
        return "admin/reservations";
    }

    @GetMapping("/reservations/view/{id}")
    public String viewReservation(@PathVariable Long id, Model model) {
        Reservation reservation = reservationService.findById(id);
        if (reservation == null) {
            return "redirect:/admin/reservations?error=reservation_not_found";
        }
        
        model.addAttribute("reservation", reservation);
        return "admin/reservation-detail";
    }

    @PostMapping("/reservations/{id}/cancel")
    public String cancelReservation(@PathVariable Long id) {
        try {
            reservationService.cancelReservation(id);
            return "redirect:/admin/reservations?success=reservation_cancelled";
        } catch (Exception e) {
            return "redirect:/admin/reservations?error=cancel_failed";
        }
    }

    @PostMapping("/reservations/{id}/confirm")
    public String confirmReservation(@PathVariable Long id) {
        try {
            reservationService.confirmReservation(id);
            return "redirect:/admin/reservations?success=reservation_confirmed";
        } catch (Exception e) {
            return "redirect:/admin/reservations?error=confirm_failed";
        }
    }

    @GetMapping("/reservations/export")
    public String exportReservations(
            @RequestParam(required = false) String format,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Model model) {

        List<Reservation> reservations;

        if (startDate != null && !startDate.isBlank() && endDate != null && !endDate.isBlank()) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            reservations = reservationService.findByDateBetween(start, end);
        } else {
            reservations = reservationService.findAll();
        }

        model.addAttribute("reservations", reservations);
        model.addAttribute("showAll", true);
        model.addAttribute("exportMode", true);
        model.addAttribute("exportFormat", format);
        populateStats(model, reservations);
        return "admin/reservations";
    }

    private void populateStats(Model model, List<Reservation> reservations) {
        long totalReservations = reservations.size();
        long activeReservations = reservations.stream()
            .filter(r -> r != null && r.getStatus() == ReservationStatus.CONFIRMED)
            .count();
        long pendingReservations = reservations.stream()
            .filter(r -> r != null && r.getStatus() == ReservationStatus.PENDING)
            .count();
        long cancelledReservations = reservations.stream()
            .filter(r -> r != null && r.getStatus() == ReservationStatus.CANCELLED)
            .count();

        model.addAttribute("totalReservations", totalReservations);
        model.addAttribute("activeReservations", activeReservations);
        model.addAttribute("pendingReservations", pendingReservations);
        model.addAttribute("cancelledReservations", cancelledReservations);
    }
}

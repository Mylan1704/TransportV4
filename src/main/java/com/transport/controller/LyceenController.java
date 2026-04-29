package com.transport.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.google.zxing.WriterException;
import com.transport.entity.Bus;
import com.transport.entity.Reservation;
import com.transport.entity.ReservationStatus;
import com.transport.entity.User;
import com.transport.service.BusService;
import com.transport.service.ReservationService;
import com.transport.service.UserService;
import com.transport.util.QRCodeUtil;

@Controller
@RequestMapping("/lyceen")
public class LyceenController {
    @Autowired
    private BusService busService;
    @Autowired
    private UserService userService;
    @Autowired
    private ReservationService reservationService;

    @GetMapping("/home")
    public String home(@RequestParam(required = false) LocalDate date, Model model) throws WriterException, IOException {
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();
        populateBusesForDate(selectedDate, model);
        return "lyceen/home";
    }

    @GetMapping("/buses")
    public String getBusesForDate(@RequestParam LocalDate date, Model model) throws WriterException, IOException {
        populateBusesForDate(date, model);
        return "lyceen/home";
    }

    @PostMapping("/reserver/{busId}")
    public String reserver(@PathVariable Long busId,
                          @RequestParam LocalDate dateReservation,
                          @RequestParam(required = false) String reservePour,
                          @RequestParam(required = false) String nomBeneficiaire,
                          @RequestParam(required = false) String prenomBeneficiaire,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes,
                          Model model) throws WriterException, IOException {
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable");
            return "redirect:/lyceen/home";
        }

        if (reservationService.hasReservationForDate(user, dateReservation)) {
            redirectAttributes.addFlashAttribute("error", 
                "Vous avez deja une reservation pour cette date");
            return "redirect:/lyceen/buses?date=" + dateReservation;
        }

        Bus bus = busService.findById(busId);
        if (bus == null) {
            redirectAttributes.addFlashAttribute("error", "Bus introuvable");
            return "redirect:/lyceen/buses?date=" + dateReservation;
        }

        int placesDisponibles = busService.getPlacesDisponibles(bus, dateReservation);
        if (placesDisponibles <= 0) {
            redirectAttributes.addFlashAttribute("error", "Ce bus est complet pour cette date");
            return "redirect:/lyceen/buses?date=" + dateReservation;
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBus(bus);
        reservation.setDate(dateReservation);
        reservation.setHeure(bus.getHeureArrivee() != null ? bus.getHeureArrivee() : LocalTime.of(8, 0));
        reservation.setStatus(ReservationStatus.CONFIRMED);

        String nomTicket;
        String prenomTicket;
        if ("autre".equals(reservePour)
            && nomBeneficiaire != null && !nomBeneficiaire.isBlank()
            && prenomBeneficiaire != null && !prenomBeneficiaire.isBlank()) {
            nomTicket = nomBeneficiaire.trim();
            prenomTicket = prenomBeneficiaire.trim();
        } else {
            nomTicket = user.getLastName();
            prenomTicket = user.getFirstName();
        }

        reservationService.save(reservation);

        String ticketInfo = String.format("Ticket: %s %s - Bus N°%s - Date: %s - Heure: %s",
            prenomTicket,
            nomTicket,
            bus.getNumero(),
            dateReservation.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getHeure().format(DateTimeFormatter.ofPattern("HH:mm")));

        String qrCode = QRCodeUtil.generateQRCodeImage(ticketInfo, 200, 200);

        model.addAttribute("user", user);
        model.addAttribute("qrCode", qrCode);
        model.addAttribute("reservation", reservation);
        model.addAttribute("nomBeneficiaire", nomTicket);
        model.addAttribute("prenomBeneficiaire", prenomTicket);
        model.addAttribute("reservePour", reservePour);

        return "lyceen/ticket";
    }

    private void populateBusesForDate(LocalDate date, Model model) throws WriterException, IOException {
        List<Bus> buses = busService.findAllWithDisponibilites(date);

        Map<Long, String> conducteurQrCodes = new HashMap<>();
        Map<Long, Integer> placesDisponiblesByBus = new HashMap<>();

        for (Bus bus : buses) {
            placesDisponiblesByBus.put(bus.getId(), busService.getPlacesDisponibles(bus, date));
            if (bus.getConducteur() != null) {
                String qrContent = "Chauffeur: " + bus.getConducteur().getNom() + " " + bus.getConducteur().getPrenom();
                String qrCode = QRCodeUtil.generateQRCodeImage(qrContent, 120, 120);
                conducteurQrCodes.put(bus.getId(), qrCode);
            }
        }

        model.addAttribute("dateSelection", true);
        model.addAttribute("selectedDate", date);
        model.addAttribute("buses", buses);
        model.addAttribute("conducteurQrCodes", conducteurQrCodes);
        model.addAttribute("placesDisponiblesByBus", placesDisponiblesByBus);
    }

    @PostMapping("/annuler/{reservationId}")
    public String annulerReservation(@PathVariable Long reservationId,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes) {
        Reservation reservation = reservationService.findById(reservationId);
        if (reservation != null && reservation.getUser().getUsername().equals(userDetails.getUsername())) {
            reservationService.annulerReservation(reservationId);
            redirectAttributes.addFlashAttribute("message", "Réservation annulée avec succès");
        }
        return "redirect:/lyceen/mes-reservations";
    }

    @GetMapping("/mes-reservations")
    public String mesReservations(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        try {
            User user = userService.findByUsername(userDetails.getUsername());
            List<Reservation> activeReservations = reservationService.findActiveReservationsByUser(user);
            List<Reservation> cancelledReservations = reservationService.findCancelledReservationsByUser(user);
            List<Reservation> allReservations = reservationService.findByUser(user);
            
            model.addAttribute("activeReservations", activeReservations);
            model.addAttribute("cancelledReservations", cancelledReservations);
            model.addAttribute("reservations", allReservations);
            model.addAttribute("user", user);
            
            return "lyceen/mes-reservations";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Erreur lors du chargement des réservations");
            return "lyceen/mes-reservations";
        }
    }

    @GetMapping("/ticket/{reservationId}")
    public String viewTicket(@PathVariable Long reservationId, 
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) throws WriterException, IOException {
        try {
            User user = userService.findByUsername(userDetails.getUsername());
            Reservation reservation = reservationService.findById(reservationId);
            
            if (reservation == null || !reservation.getUser().getId().equals(user.getId())) {
                return "redirect:/lyceen/mes-reservations?error=invalid-ticket";
            }

            String ticketInfo = String.format("Ticket: %s %s - Bus N°%s - Date: %s - Heure: %s",
                user.getFirstName(), 
                user.getLastName(), 
                reservation.getBus().getNumero(),
                reservation.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                reservation.getHeure().format(DateTimeFormatter.ofPattern("HH:mm")));
                
            String qrCode = QRCodeUtil.generateQRCodeImage(ticketInfo, 200, 200);
            
            model.addAttribute("reservation", reservation);
            model.addAttribute("user", user);
            model.addAttribute("qrCode", qrCode);
            
            return "lyceen/ticket";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/lyceen/mes-reservations?error=ticket-error";
        }
    }
}

package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.entity.Reservation;
import tn.esprit.spring.autolocnasriayari.repository.VehiculeRepository;
import tn.esprit.spring.autolocnasriayari.security.AppUserRepository;
import tn.esprit.spring.autolocnasriayari.security.Role;
import tn.esprit.spring.autolocnasriayari.service.Interface.IReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationController {
IReservationService reservationService ;
private final AppUserRepository userRepository;
private final VehiculeRepository vehiculeRepository;

    /** Non-null only for AGENCE_ADMIN users: the agency they are scoped to. */
    private Long agencyAdminAgenceId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return userRepository.findByUsername(auth.getName())
                .filter(u -> u.getRole() == Role.AGENCE_ADMIN)
                .map(u -> u.getAgence() == null ? null : u.getAgence().getIdAgence())
                .orElse(null);
    }

    private void checkOwnAgence(Reservation reservation) {
        Long aid = agencyAdminAgenceId();
        if (aid == null) return;
        Long owner = reservation.getVehicule() == null || reservation.getVehicule().getAgence() == null
                ? null : reservation.getVehicule().getAgence().getIdAgence();
        if (owner == null || owner != aid) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé à votre agence");
        }
    }

    @PostMapping("/add")
    public Reservation creer(@RequestBody Reservation reservation) {
        Long aid = agencyAdminAgenceId();
        if (aid != null) {
            // Agency admins may only book vehicles from their own fleet
            vehiculeRepository.findById(reservation.getVehicule().getIdVehicule())
                    .ifPresent(v -> checkOwnAgence(Reservation.builder().vehicule(v).build()));
        }
        return reservationService.creer(reservation);
    }
    @GetMapping("/search/{id}")
    public Reservation obtenirParId(@PathVariable Long id) {
        return reservationService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Reservation> listerTous() {
        List<Reservation> all = reservationService.listerTous();
        Long aid = agencyAdminAgenceId();
        if (aid == null) return all;
        return all.stream()
                .filter(r -> r.getVehicule() != null && r.getVehicule().getAgence() != null
                        && r.getVehicule().getAgence().getIdAgence() == aid)
                .toList();
    }
    @PutMapping("/update")
    public Reservation mettreAJour(@RequestBody Reservation reservation) {
        checkOwnAgence(reservationService.obtenirParId(reservation.getIdReservation()));
        checkOwnAgence(reservation);
        return reservationService.mettreAJour(reservation);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        checkOwnAgence(reservationService.obtenirParId(id));
        reservationService.supprimer(id);
    }

    @PostMapping("/addAffect")
    public Client clientReservation(@RequestBody Client client) {
        return reservationService.clientReservation(client);
    }
    @PutMapping("/desaffectVehicule/{idReservation}")
    public Reservation desaffecterReservationVehicule(@PathVariable Long idReservation) {
        return reservationService.desaffecterReservationVehicule(idReservation);
    }

    @PostMapping("/addContrat")
    public Reservation ajouterContartReservation(@RequestBody Reservation r) {
        return reservationService.ajouterContartReservation(r);
    }
    @PutMapping("/VehiculeReservation/{im}/{marque}/{cv}/{dateDebut}/{dateFin}")
    public Reservation obtenirParId(@PathVariable String im, @PathVariable String marque, @PathVariable CategorieVehicule cv ,@PathVariable LocalDate dateDebut, @PathVariable LocalDate dateFin) {
        return reservationService.vehiculeReservation(im, marque, cv, dateDebut, dateFin);
    }
}

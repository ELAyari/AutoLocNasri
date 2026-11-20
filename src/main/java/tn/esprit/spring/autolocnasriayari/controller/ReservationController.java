package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.entity.Reservation;
import tn.esprit.spring.autolocnasriayari.service.Interface.IReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationController {
IReservationService reservationService ;
    @PostMapping("/add")
    public Reservation creer(@RequestBody Reservation reservation) {
        return reservationService.creer(reservation);
    }
    @GetMapping("/search/{id}")
    public Reservation obtenirParId(@PathVariable Long id) {
        return reservationService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Reservation> listerTous() {
        return reservationService.listerTous();
    }
    @PutMapping("/update")
    public Reservation mettreAJour(@RequestBody Reservation reservation) {
        return reservationService.mettreAJour(reservation);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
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

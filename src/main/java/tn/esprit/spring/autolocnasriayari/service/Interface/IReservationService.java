package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.entity.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    Reservation creer(Reservation reservation);

    Reservation obtenirParId(Long id);

    List<Reservation> listerTous();

    Reservation mettreAJour(Reservation reservation);

    void supprimer(Long id);
    Client clientReservation(Client c);
    Reservation ajouterContartReservation(Reservation r);
    Reservation desaffecterReservationVehicule(Long idReservation);

    Reservation vehiculeReservation(String im , String marque , CategorieVehicule cv , LocalDate dateDebut, LocalDate dateFin);
    void reschron ();
}

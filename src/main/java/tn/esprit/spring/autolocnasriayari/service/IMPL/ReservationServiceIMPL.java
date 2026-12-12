package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.*;
import tn.esprit.spring.autolocnasriayari.repository.ClientRepository;
import tn.esprit.spring.autolocnasriayari.repository.ReservationRepository;
import tn.esprit.spring.autolocnasriayari.repository.VehiculeRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IReservationService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
@AllArgsConstructor
public class ReservationServiceIMPL implements IReservationService {
    ReservationRepository reservationRepository;
    ClientRepository clientRepository;
    VehiculeRepository vehiculeRepository;
    @Override
    public Reservation creer(Reservation reservation) {
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null
                || !reservation.getDateFin().isAfter(reservation.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }
        if (reservation.getVehicule() == null) {
            throw new IllegalArgumentException("Un véhicule est requis pour réserver.");
        }
        boolean overlap = ((List<Reservation>) reservationRepository.findAll()).stream()
                .anyMatch(r -> r.getVehicule() != null
                        && r.getVehicule().getIdVehicule() == reservation.getVehicule().getIdVehicule()
                        && (r.getStatut() == StatutReservation.EN_ATTENTE || r.getStatut() == StatutReservation.CONFIRMEE)
                        && reservation.getDateDebut().isBefore(r.getDateFin())
                        && reservation.getDateFin().isAfter(r.getDateDebut()));
        if (overlap) {
            throw new IllegalArgumentException("Ce véhicule est déjà réservé sur ces dates.");
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation obtenirParId(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    @Override
    public List<Reservation> listerTous() {
        return (List<Reservation>) reservationRepository.findAll();
    }

    @Override
    public Reservation mettreAJour(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public void supprimer(Long id) {
    reservationRepository.deleteById(id);
    }

    @Override
    public Client clientReservation(Client c) {
        clientRepository.save(c);
        for(Reservation reservation  : c.getReservations()){
            reservation.setClient(c);
            reservationRepository.save(reservation);
        }
        return c ;
    }

    @Override
    public Reservation ajouterContartReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public Reservation desaffecterReservationVehicule(Long idReservation) {
        Reservation reservation = reservationRepository.findById(idReservation).orElse(null);
            assert reservation !=null;
        reservation.setVehicule(null);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation vehiculeReservation(String im, String marque, CategorieVehicule cv, LocalDate d, LocalDate f) {
        List<Reservation> reservation = reservationRepository.findByDateDebutGreaterThanAndDateFinLessThan(d,f);
        Vehicule vehicule = vehiculeRepository.findByImmatriculationAndMarqueAndCategorie(im,marque,cv);
        assert vehicule !=null;
        for (Reservation r : reservation) {
            r.setVehicule(vehicule);
        }
        reservationRepository.saveAll(reservation);
        return null;
    }

    @Scheduled(fixedRate = 60000, timeUnit = TimeUnit.SECONDS ,initialDelay = 0)
    @Transactional
    public void reschron() {
        List<Reservation> reservations = reservationRepository.autoAnnule(
                LocalDate.now(ZoneId.systemDefault()), StatutReservation.CONFIRMEE);

        for (Reservation r : reservations) {
            r.setStatut(StatutReservation.TERMINEE);
        }

        reservationRepository.saveAll(reservations);
    }


}

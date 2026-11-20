package tn.esprit.spring.autolocnasriayari.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import tn.esprit.spring.autolocnasriayari.dto.ReservationDTO;
import tn.esprit.spring.autolocnasriayari.entity.Reservation;
import tn.esprit.spring.autolocnasriayari.entity.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends CrudRepository<Reservation, Long> {

    List<Reservation> findByDateDebutGreaterThanAndDateFinLessThan(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    @Query("""
        SELECT new tn.esprit.spring.autolocnasriayari.dto.ReservationDTO(
            r.dateDebut,
            r.dateFin,
            r.statut
        )
        FROM Reservation r
        WHERE r.dateFin < :current
          AND r.statut = :statut
        """)
    List<ReservationDTO> autoAnnuleDTO(@Param("current") LocalDate current,
                                      @Param("statut") StatutReservation statut);



    @Query("""
        SELECT r FROM Reservation r
        WHERE r.dateFin < :current
          AND r.statut = :statut
        """)
    List<Reservation> autoAnnule(@Param("current") LocalDate current,
                                 @Param("statut") StatutReservation statut);
}
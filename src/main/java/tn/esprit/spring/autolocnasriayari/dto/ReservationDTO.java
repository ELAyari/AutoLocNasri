package tn.esprit.spring.autolocnasriayari.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.spring.autolocnasriayari.entity.StatutReservation;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
}
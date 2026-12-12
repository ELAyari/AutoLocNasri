package tn.esprit.spring.autolocnasriayari.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)

public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idReservation ;
    LocalDate dateDebut;
    LocalDate dateFin ;
    @Enumerated(EnumType.STRING)
    StatutReservation statut ;
    @ManyToOne
    Vehicule vehicule ;
    @ManyToOne
    Client client ;
    @OneToOne
    Contrat contrat ;
}

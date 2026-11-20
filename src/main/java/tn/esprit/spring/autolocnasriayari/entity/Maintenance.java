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
public class Maintenance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idMaintenance ;
    LocalDate dateDebut ;
    LocalDate dateFin ;
    String description ;
    @ManyToOne
    Vehicule vehicule;
}

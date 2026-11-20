package tn.esprit.spring.autolocnasriayari.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Vehicule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idVehicule ;
    String immatriculation ;
    String marque ;
    String modele ;
    @Enumerated(EnumType.STRING)

    CategorieVehicule categorie;
    BigDecimal tarifJournalier;
    @Enumerated(EnumType.STRING)
    StatutVehicule statut ;
    @JsonIgnore
    @ManyToOne
    Agence agence ;
    @OneToMany(mappedBy = "vehicule")
    List<Reservation> reservations;
    @ManyToMany
    List<Equipement> equipements;
}

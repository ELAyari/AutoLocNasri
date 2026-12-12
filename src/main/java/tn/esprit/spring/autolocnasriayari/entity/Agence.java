package tn.esprit.spring.autolocnasriayari.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Agence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idAgence ;
    String nom ;
    String ville ;
    String adresse ;
    String telephone ;
    @JsonIgnore
    @OneToMany(mappedBy = "agence")
    List <Employe> employes ;

    @JsonIgnore
    @OneToMany(mappedBy = "agence")
    List <Vehicule> vehicules ;
}

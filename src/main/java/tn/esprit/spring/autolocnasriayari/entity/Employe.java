package tn.esprit.spring.autolocnasriayari.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "Employe_T")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Employe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = "id")
    long    idEmploye;
    @NotBlank
    @Size(min = 2, max = 10)
    String nom ;
    @Pattern(regexp = "^[A-Z].*$")
    @Size(min = 2, max = 5)
    String prenom ; //start with A-Z ,2-5 letter
    @Enumerated(EnumType.STRING)
    RoleEmploye role ;
    @ManyToOne
    Agence agence ;
}

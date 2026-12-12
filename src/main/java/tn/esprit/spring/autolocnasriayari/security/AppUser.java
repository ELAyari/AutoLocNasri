package tn.esprit.spring.autolocnasriayari.security;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
import tn.esprit.spring.autolocnasriayari.entity.Client;

@Entity
@Table(name = "AppUser")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;

    @Column(unique = true, nullable = false)
    String username;

    @Column(nullable = false)
    String password;

    @Enumerated(EnumType.STRING)
    Role role;

    @OneToOne
    Client client;

    /** Set only for AGENCE_ADMIN users: the agency whose data they manage. */
    @ManyToOne
    Agence agence;
}

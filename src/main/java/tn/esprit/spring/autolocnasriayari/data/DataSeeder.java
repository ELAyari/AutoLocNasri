package tn.esprit.spring.autolocnasriayari.data;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.esprit.spring.autolocnasriayari.entity.*;
import tn.esprit.spring.autolocnasriayari.repository.*;
import tn.esprit.spring.autolocnasriayari.security.AppUser;
import tn.esprit.spring.autolocnasriayari.security.AppUserRepository;
import tn.esprit.spring.autolocnasriayari.security.Role;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AgenceRepository agenceRepository;
    private final ClientRepository clientRepository;
    private final ContratRepository contratRepository;
    private final EmployeRepository employeRepository;
    private final EquipementRepository equipementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (appUserRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();

        Agence tunis = agenceRepository.save(Agence.builder()
                .nom("AutoLoc Tunis Centre").ville("Tunis").adresse("12 Avenue Habib Bourguiba")
                .telephone("+216 71 123 456").build());
        Agence ariana = agenceRepository.save(Agence.builder()
                .nom("AutoLoc Ariana").ville("Ariana").adresse("Rue du Lac Turkana, Les Berges du Lac")
                .telephone("+216 71 987 654").build());
        Agence sousse = agenceRepository.save(Agence.builder()
                .nom("AutoLoc Sousse Marina").ville("Sousse").adresse("Avenue Habib Thameur")
                .telephone("+216 73 456 789").build());
        Agence djerba = agenceRepository.save(Agence.builder()
                .nom("AutoLoc Djerba Aéroport").ville("Djerba").adresse("Aéroport International Djerba-Zarzis")
                .telephone("+216 75 321 654").build());

        Equipement clim = equipementRepository.save(Equipement.builder().libelle("Climatisation").build());
        Equipement bluetooth = equipementRepository.save(Equipement.builder().libelle("Bluetooth").build());
        Equipement gps = equipementRepository.save(Equipement.builder().libelle("GPS").build());
        Equipement camera = equipementRepository.save(Equipement.builder().libelle("Caméra de recul").build());
        Equipement carplay = equipementRepository.save(Equipement.builder().libelle("Apple CarPlay").build());
        Equipement siegeBebe = equipementRepository.save(Equipement.builder().libelle("Siège bébé").build());
        Equipement regulateur = equipementRepository.save(Equipement.builder().libelle("Régulateur de vitesse").build());

        Vehicule clio = vehicule("Renault", "Clio 5", "245 TUN 8910", CategorieVehicule.CITADINE,
                95, StatutVehicule.DISPONIBLE, tunis, List.of(clim, bluetooth, carplay));
        Vehicule picanto = vehicule("Kia", "Picanto", "318 TUN 4421", CategorieVehicule.CITADINE,
                80, StatutVehicule.DISPONIBLE, ariana, List.of(clim, bluetooth));
        Vehicule i10 = vehicule("Hyundai", "i10", "127 TUN 6650", CategorieVehicule.CITADINE,
                85, StatutVehicule.LOUE, tunis, List.of(clim, bluetooth, siegeBebe));
        Vehicule peugeot208 = vehicule("Peugeot", "208", "402 TUN 1178", CategorieVehicule.CITADINE,
                100, StatutVehicule.DISPONIBLE, sousse, List.of(clim, gps, camera));
        Vehicule dolphin = vehicule("BYD", "Dolphin", "563 TUN 2204", CategorieVehicule.CITADINE,
                140, StatutVehicule.DISPONIBLE, ariana, List.of(clim, gps, carplay, camera));
        Vehicule ibiza = vehicule("Seat", "Ibiza", "190 TUN 7732", CategorieVehicule.BERLINE,
                120, StatutVehicule.DISPONIBLE, tunis, List.of(clim, bluetooth, regulateur));
        Vehicule golf = vehicule("Volkswagen", "Golf 8", "277 TUN 3345", CategorieVehicule.BERLINE,
                150, StatutVehicule.DISPONIBLE, ariana, List.of(clim, gps, carplay, regulateur));
        Vehicule octavia = vehicule("Skoda", "Octavia", "361 TUN 5567", CategorieVehicule.BERLINE,
                165, StatutVehicule.MAINTENANCE, sousse, List.of(clim, gps, regulateur));
        Vehicule classeC = vehicule("Mercedes", "Classe C", "009 TUN 1002", CategorieVehicule.BERLINE,
                320, StatutVehicule.DISPONIBLE, tunis, List.of(clim, gps, camera, carplay, regulateur));
        Vehicule duster = vehicule("Dacia", "Duster", "284 TUN 9081", CategorieVehicule.SUV,
                160, StatutVehicule.DISPONIBLE, djerba, List.of(clim, gps, camera, siegeBebe));
        Vehicule tucson = vehicule("Hyundai", "Tucson", "156 TUN 4478", CategorieVehicule.SUV,
                210, StatutVehicule.DISPONIBLE, tunis, List.of(clim, gps, carplay, camera, regulateur));
        Vehicule tiggo = vehicule("Chery", "Tiggo 8 Pro", "477 TUN 6633", CategorieVehicule.SUV,
                200, StatutVehicule.LOUE, ariana, List.of(clim, gps, camera, carplay));
        Vehicule sportage = vehicule("Kia", "Sportage", "395 TUN 7719", CategorieVehicule.SUV,
                205, StatutVehicule.DISPONIBLE, djerba, List.of(clim, gps, camera, regulateur));
        Vehicule kangoo = vehicule("Renault", "Kangoo", "211 TUN 3056", CategorieVehicule.UTILITAIRE,
                130, StatutVehicule.DISPONIBLE, sousse, List.of(clim, bluetooth));

        Client amine = client("Ben Salah", "Amine", "amine.bensalah@mail.tn", "+216 22 145 678", "TN-112233", today.minusMonths(8));
        Client salma = client("Trabelsi", "Salma", "salma.trabelsi@mail.tn", "+216 55 234 890", "TN-445566", today.minusMonths(5));
        Client youssef = client("Gharbi", "Youssef", "youssef.gharbi@mail.tn", "+216 98 765 432", "TN-778899", today.minusMonths(3));
        Client ines = client("Bouazizi", "Ines", "ines.bouazizi@mail.tn", "+216 21 334 556", "TN-334455", today.minusMonths(2));
        Client mehdi = client("Chaabane", "Mehdi", "mehdi.chaabane@mail.tn", "+216 27 889 001", "TN-667788", today.minusWeeks(6));
        Client rania = client("Mansouri", "Rania", "rania.mansouri@mail.tn", "+216 50 112 334", "TN-990011", today.minusWeeks(2));

        employeRepository.save(Employe.builder().nom("Jaziri").prenom("Karim").role(RoleEmploye.MANAGER).agence(tunis).build());
        employeRepository.save(Employe.builder().nom("Ben Amor").prenom("Nour").role(RoleEmploye.AGENT).agence(sousse).build());
        employeRepository.save(Employe.builder().nom("Ferchichi").prenom("Slim").role(RoleEmploye.AGENT).agence(djerba).build());

        reservation(clio, amine, today.minusDays(70), today.minusDays(65), StatutReservation.TERMINEE, ModePaiement.CARTE);
        reservation(duster, salma, today.minusDays(45), today.minusDays(38), StatutReservation.TERMINEE, ModePaiement.ESPECES);
        reservation(tucson, youssef, today.minusDays(20), today.minusDays(13), StatutReservation.TERMINEE, ModePaiement.VIREMENT);
        reservation(tiggo, amine, today.minusDays(5), today.plusDays(1), StatutReservation.CONFIRMEE, ModePaiement.ESPECES);
        reservation(golf, mehdi, today.plusDays(2), today.plusDays(4), StatutReservation.CONFIRMEE, null);
        reservation(picanto, ines, today.plusDays(5), today.plusDays(6), StatutReservation.CONFIRMEE, ModePaiement.CARTE);
        reservation(sportage, rania, today.plusDays(9), today.plusDays(12), StatutReservation.EN_ATTENTE, null);
        reservation(clio, youssef, today.plusDays(3), today.plusDays(7), StatutReservation.EN_ATTENTE, null);
        reservation(classeC, salma, today.minusDays(30), today.minusDays(25), StatutReservation.ANNULEE, null);

        maintenanceRepository.save(Maintenance.builder()
                .dateDebut(today.minusDays(3)).dateFin(today.plusDays(4))
                .description("Révision complète et changement des plaquettes de frein")
                .vehicule(octavia).build());
        maintenanceRepository.save(Maintenance.builder()
                .dateDebut(today.minusDays(1)).dateFin(today.plusDays(2))
                .description("Remplacement du pare-brise")
                .vehicule(kangoo).build());

        appUserRepository.save(AppUser.builder()
                .username("admin").password(passwordEncoder.encode("admin123")).role(Role.ADMIN).build());
        appUserRepository.save(AppUser.builder()
                .username("client").password(passwordEncoder.encode("client123"))
                .role(Role.CLIENT).client(amine).build());

        // One scoped admin account per agency (password: admin123)
        appUserRepository.save(AppUser.builder()
                .username("tunis_admin").password(passwordEncoder.encode("admin123"))
                .role(Role.AGENCE_ADMIN).agence(tunis).build());
        appUserRepository.save(AppUser.builder()
                .username("sousse_admin").password(passwordEncoder.encode("admin123"))
                .role(Role.AGENCE_ADMIN).agence(sousse).build());
        appUserRepository.save(AppUser.builder()
                .username("djerba_admin").password(passwordEncoder.encode("admin123"))
                .role(Role.AGENCE_ADMIN).agence(djerba).build());
        appUserRepository.save(AppUser.builder()
                .username("ariana_admin").password(passwordEncoder.encode("admin123"))
                .role(Role.AGENCE_ADMIN).agence(ariana).build());
    }

    private Vehicule vehicule(String marque, String modele, String immatriculation,
                              CategorieVehicule categorie, double tarif, StatutVehicule statut,
                              Agence agence, List<Equipement> equipements) {
        return vehiculeRepository.save(Vehicule.builder()
                .marque(marque).modele(modele).immatriculation(immatriculation)
                .categorie(categorie).tarifJournalier(BigDecimal.valueOf(tarif))
                .statut(statut).agence(agence).equipements(equipements).build());
    }

    private Client client(String nom, String prenom, String email, String telephone,
                          String numPermis, LocalDate inscription) {
        return clientRepository.save(Client.builder()
                .nom(nom).prenom(prenom).email(email).telephone(telephone)
                .numPermis(numPermis).dateInscription(inscription).build());
    }

    private void reservation(Vehicule vehicule, Client client, LocalDate debut, LocalDate fin,
                             StatutReservation statut, ModePaiement mode) {
        Reservation reservation = Reservation.builder()
                .vehicule(vehicule).client(client)
                .dateDebut(debut).dateFin(fin).statut(statut)
                .build();
        if (statut == StatutReservation.CONFIRMEE || statut == StatutReservation.TERMINEE) {
            long jours = Math.max(1, ChronoUnit.DAYS.between(debut, fin));
            BigDecimal total = vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(jours));
            Contrat contrat = contratRepository.save(Contrat.builder()
                    .dateSignature(debut.minusDays(2)).montantTotal(total).valide(true).build());
            reservation.setContrat(contrat);
            reservationRepository.save(reservation);
            if (mode != null) {
                paiementRepository.save(Paiement.builder()
                        .montant(total).datePaiement(debut.minusDays(1))
                        .modePaiement(mode).c(contrat).build());
            }
        } else {
            reservationRepository.save(reservation);
        }
    }
}

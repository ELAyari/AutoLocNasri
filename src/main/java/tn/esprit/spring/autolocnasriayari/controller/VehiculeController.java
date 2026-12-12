package tn.esprit.spring.autolocnasriayari.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
import tn.esprit.spring.autolocnasriayari.entity.StatutVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Vehicule;
import tn.esprit.spring.autolocnasriayari.security.AppUserRepository;
import tn.esprit.spring.autolocnasriayari.security.Role;
import tn.esprit.spring.autolocnasriayari.service.Interface.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/Vehicule")
@Tag(name="Gestion Vehicule", description="Gestion des vehicules du systeme de location")
public class VehiculeController {
    private final IVehiculeService vehiculeService;
    private final AppUserRepository userRepository;

    /** Non-null only for AGENCE_ADMIN users: the agency they are scoped to. */
    private Long agencyAdminAgenceId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return userRepository.findByUsername(auth.getName())
                .filter(u -> u.getRole() == Role.AGENCE_ADMIN)
                .map(u -> u.getAgence() == null ? null : u.getAgence().getIdAgence())
                .orElse(null);
    }

    private void forceOwnAgence(Vehicule vehicule) {
        Long aid = agencyAdminAgenceId();
        if (aid != null) {
            Agence agence = new Agence();
            agence.setIdAgence(aid);
            vehicule.setAgence(agence);
        }
    }

    private void checkOwnAgence(Vehicule vehicule) {
        Long aid = agencyAdminAgenceId();
        if (aid != null && (vehicule.getAgence() == null || vehicule.getAgence().getIdAgence() != aid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé à votre agence");
        }
    }

    @Operation(summary = "Cree un vehicule", description = "Ajoute un vehicule au systeme")
    @PostMapping("/add")
    public Vehicule creer(@RequestBody Vehicule vehicule) {
        forceOwnAgence(vehicule);
        return vehiculeService.creer(vehicule);
    }
    @Operation(summary = "Rechercher un vehicule par son id", description = "Retourne un vehicule si trouve")
    @GetMapping("/search/{id}")
    public Vehicule obtenirParId(@PathVariable Long id) {
        return vehiculeService.obtenirParId(id);
    }
    @Operation(summary = "Lister tous les vehicules")
    @GetMapping("/list")
    public List<Vehicule> listerTous() {
        return vehiculeService.listerTous();
    }
    @Operation(summary = "Mettre a jour un vehicule")
    @PutMapping("/update")
    public Vehicule mettreAJour(@RequestBody Vehicule vehicule) {
        checkOwnAgence(vehiculeService.obtenirParId(vehicule.getIdVehicule()));
        forceOwnAgence(vehicule);
        return vehiculeService.mettreAJour(vehicule);
    }
    @Operation(summary = "Supprimer un vehicule par son id")
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        checkOwnAgence(vehiculeService.obtenirParId(id));
        vehiculeService.supprimer(id);
    }
    @Operation(summary = "Affecter un equipement a un vehicule")
    @PutMapping("/update/{idV}/{idEq}")
    public void vehicleEquipment(@PathVariable Long idV, @PathVariable Long idEq) {
        vehiculeService.vehiculeEquipement(idV, idEq);
    }
    @Operation(summary = "Desaffecter un equipement d'un vehicule")
    @PutMapping("/desaffectEquipement/{idVehicule}/{idEquipement}")
    public Vehicule desaffecterEquipementVehicule(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.desaffecterEquipementVehicule(idVehicule, idEquipement);
    }
    @Operation(summary = "Rechercher les vehicules par marque", description = "Retourne les vehicules de la marque demande")
    @GetMapping("/list/marque/{mq}")
    public List<Vehicule> listerbymarque(@PathVariable String mq) {
        return vehiculeService.listerbymarque(mq);
    }
    @Operation(summary = "Rechercher les vehicules dont la marque contient un mot")
    @GetMapping("/list/contain/{mqcontains}")
    public List<Vehicule> listerbycontain(@PathVariable String mqcontains) {
        return vehiculeService.listerbycontain(mqcontains);
    }
    @Operation(summary = "Rechercher les vehicules dont la marque commence par une valeur")
    @GetMapping("/list/start/{mqs}")
    public List<Vehicule> listerbystartwith(@PathVariable String mqs) {
        return vehiculeService.liststartwith(mqs);
    }
    @Operation(summary = "Rechercher les vehicules dont la marque se termine par une valeur")
    @GetMapping("/list/ends/{mqe}")
    public List<Vehicule> listerendingwith(@PathVariable String mqe) {
        return vehiculeService.listendwith(mqe);
    }
    @Operation(summary = "Rechercher les vehicules par marque sans tenir compte de la casse")
    @GetMapping("/list/case/{mqc}")
    public List<Vehicule> listerbymarquecase(@PathVariable String mqc) {
        return vehiculeService.listerbymarquecase(mqc);
    }
    @Operation(summary = "Rechercher les vehicules par modele")
    @GetMapping("/list/model/{mo}")
    public List<Vehicule> listerbymodele(@PathVariable String mo) {
        return vehiculeService.listerbymodel(mo);
    }
    @Operation(summary = "Verifier si un vehicule existe avec une immatriculation donnee")
    @GetMapping("/list/exist/{im}")
    public Boolean existmatricule(@PathVariable String im) {
        return vehiculeService.existebymatricule(im);
    }
    @Operation(summary = "Compter les vehicules d'une marque")
    @GetMapping("/list/count/{cmarque}")
    public Long countbymarque(@PathVariable String cmarque) {
        return vehiculeService.countbymarque(cmarque);
    }

    @Operation(summary = "Rechercher les vehicules dont le tarif journalier est superieur a une valeur")
    @GetMapping("/list/tarifB/{t}")
    public List<Vehicule> listerbytarif(@PathVariable BigDecimal t) {
        return vehiculeService.listerbytarifbig(t);
    }
    @Operation(summary = "Rechercher les vehicules dont le tarif journalier est inferieur a une valeur")
    @GetMapping("/list/tarifS/{t}")
    public List<Vehicule> listerbytarifS(@PathVariable BigDecimal t) {
        return vehiculeService.listerbytarifsmall(t);
    }
    @Operation(summary = "Rechercher les vehicules dont le tarif journalier est superieur ou egal a une valeur")
    @GetMapping("/list/tarifBE/{t}")
    public List<Vehicule> listerbytarifBe(@PathVariable BigDecimal t) {
        return vehiculeService.listerbytarifbe(t);
    }
    @Operation(summary = "Rechercher les vehicules dont le tarif journalier est compris entre deux valeurs")
    @GetMapping("/list/TBetween/{t}/{t1}")
    public List<Vehicule> listerbytarifBetween(@PathVariable BigDecimal t, @PathVariable BigDecimal t1) {
        return vehiculeService.listerbytarifbetween(t, t1);
    }
    @Operation(summary = "Lister les vehicules ordonnees par tarif croissant")
    @GetMapping("/list/ordertarifasc")
    public List<Vehicule> listerbytarifasc() {
        return vehiculeService.ordertarifasc();
    }
    @Operation(summary = "Lister les vehicules ordonnees par tarif decroissant")
    @GetMapping("/list/ordertarifDesc")
    public List<Vehicule> listerbytarifdesc() {
        return vehiculeService.ordertarifdesc();
    }

    @Operation(summary = "Rechercher les vehicules d'une marque ordonnes par tarif croissant")
    @GetMapping("/list/{marque}/asc")
    public List<Vehicule> listerbymarqueOrderByTarifCroissant(@PathVariable String marque) {
        return vehiculeService.listerbymarqueOrderByTarifCroissant(marque);
    }
    @Operation(summary = "Rechercher les vehicules d'une marque dont le tarif depasse une valeur")
    @GetMapping("/list/{marque}/tarif/{t}")
    public List<Vehicule> listerbymarqueTarifDepasse(@PathVariable String marque, @PathVariable BigDecimal t) {
        return vehiculeService.listerbymarqueTarifDepasse(marque, t);
    }
    @Operation(summary = "Rechercher les vehicules par le modele OU par la marque")
    @GetMapping("/list/modelOrMarque")
    public List<Vehicule> listerParModeleOuMarque (@RequestParam(required = false) String modele,
    @RequestParam(required = false) String marque) {
        return vehiculeService.listerParModeleOuMarque(modele, marque);
    }
    @Operation(summary = "Rechercher les vehicules dont la marque figure dans une liste")
    @PostMapping("/list/marque/list")
    public List<Vehicule> listerParListeDeMarques(@RequestBody List<String> marques) {
        return vehiculeService.listerParListeDeMarques(marques);
    }
    @Operation(summary = "Rechercher les vehicules dont la marque ne figure pas dans une liste")
    @PostMapping("/list/marque/notInList")
    public List<Vehicule> listerParMarquesNonDansListe(@RequestBody List<String> marques) {
        return vehiculeService.listerParMarquesNonDansListe(marques);
    }
    @Operation(summary = "Rechercher les vehicules par leur statut")
    @GetMapping("/list/statut/{statut}")
    public List<Vehicule> listerParStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.listerParStatut(statut);
    }
    @Operation(summary = "Lister les vehicules DISPONIBLES ordonnees par tarif croissant")
    @GetMapping("/list/disponiblesAsc")
    public List<Vehicule> listerDisponiblesOrdreTarifCroissant() {
        return vehiculeService.listerDisponiblesOrdreTarifCroissant();
    }
    @Operation(summary = "Rechercher les vehicules appartenant a une agence")
    @GetMapping("/list/agence/{idAgence}")
    public List<Vehicule> listerAppartenantAgence(@PathVariable Long idAgence) {
        return vehiculeService.listerAppartenantAgence(idAgence);
    }
    @Operation(summary = "Rechercher les vehicules appartenant a une agence d'une ville donnee")
    @GetMapping("/list/agence/ville/{ville}")
    public List<Vehicule> listerAppartenantAgenceParVille(@PathVariable String ville) {
        return vehiculeService.listerAppartenantAgenceParVille(ville);
    }
    @Operation(summary = "Rechercher les vehicules d'une agence dont le nom contient une valeur")
    @GetMapping("/list/agence/nomContient/{nom}")
    public List<Vehicule> listerAppartenantAgenceNomContient( @PathVariable String nom) {
        return vehiculeService.listerAppartenantAgenceNomContient(nom);
    }
    @Operation(summary = "Rechercher les vehicules d'une agence et d'une marque donnees")
    @GetMapping("/list/agence/{idAgence}/marque/{marque}")
    public List<Vehicule> listerAppartenantAgenceMarque(@PathVariable Long idAgence, @PathVariable String marque) {
        return vehiculeService.listerAppartenantAgenceMarque(idAgence, marque);
    }
    @Operation(summary = "Lister les vehicules sans agence")
    @GetMapping("/list/sansAgence")
    public List<Vehicule> listerSansAgence() {
        return vehiculeService.listerSansAgence();
    }
    @Operation(summary = "Lister les vehicules affectes a une agence")
    @GetMapping("/list/affetesAgence")
    public List<Vehicule> listerAffectesAgence() {
        return vehiculeService.listerAffectesAgence();
    }
    @Operation(summary = "Compter les vehicules d'une agence")
    @GetMapping("/list/countAgence/{idAgence}")
    public Long compterParAgence(@PathVariable Long idAgence) {
        return vehiculeService.compterParAgence(idAgence);
    }
    @Operation(summary = "Verifier si une agence possede des vehicules")
    @GetMapping("/list/existeParAgence/{idAgence}")
    public boolean existeParAgence(@PathVariable Long idAgence) {
        return vehiculeService.existeParAgence(idAgence);
    }
}

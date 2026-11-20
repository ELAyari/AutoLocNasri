package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.Equipement;
import tn.esprit.spring.autolocnasriayari.entity.StatutVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Vehicule;
import tn.esprit.spring.autolocnasriayari.repository.EquipementRepository;
import tn.esprit.spring.autolocnasriayari.repository.VehiculeRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class VehiculeServiceIMPL implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final EquipementRepository equipementRepository;


    @Override
    public Vehicule creer(Vehicule vehicule) {
              return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule obtenirParId(Long id) {
        return vehiculeRepository.findById(id).orElse(null);
    }

    @Override
    public List<Vehicule> listerTous() {
        return (List<Vehicule>) vehiculeRepository.findAll();
    }

    @Override
    public Vehicule mettreAJour(Vehicule vehicule) {

        return vehiculeRepository.save(vehicule);
    }

    @Override
    public void supprimer(Long id) {
        vehiculeRepository.deleteById(id);
    }

    // ───── Equipements (interface method name uses capital V) ─────
    @Override
    public void vehiculeEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule).orElse(null);
        Equipement equipement = equipementRepository.findById(idEquipement).orElse(null);
        if (vehicule != null && equipement != null) {
            vehicule.getEquipements().add(equipement);
            vehiculeRepository.save(vehicule);
        }
    }

    @Override
    public Vehicule desaffecterEquipementVehicule(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule).orElse(null);
        if (vehicule != null) {
            vehicule.getEquipements().removeIf(e -> idEquipement.equals(e.getIdEquipement()));
            vehiculeRepository.save(vehicule);
        }
        return vehicule;
    }

    // ───── Recherches simples (repo methods 1-8) ─────
    @Override public List<Vehicule> listerbymarque(String marque)      { return vehiculeRepository.findByMarque(marque); }
    @Override public List<Vehicule> listerbycontain(String marque)     { return vehiculeRepository.findByMarqueContains(marque); }
    @Override public List<Vehicule> liststartwith(String marque)       { return vehiculeRepository.findByMarqueStartingWith(marque); }
    @Override public List<Vehicule> listendwith(String marque)         { return vehiculeRepository.findByMarqueEndingWith(marque); }
    @Override public List<Vehicule> listerbymarquecase(String marque)  { return vehiculeRepository.findByMarqueIgnoreCase(marque); }
    @Override public List<Vehicule> listerbymodel(String modele)       { return vehiculeRepository.findByModele(modele); }
    @Override public boolean existebymatricule(String im)              { return vehiculeRepository.existsByImmatriculation(im); }
    @Override public Long countbymarque(String marque)                 { return vehiculeRepository.countByMarque(marque); }

    @Override public List<Vehicule> listerbytarifbig(BigDecimal t)              { return vehiculeRepository.findByTarifJournalierGreaterThan(t); }
    @Override public List<Vehicule> listerbytarifsmall(BigDecimal t)            { return vehiculeRepository.findByTarifJournalierLessThan(t); }
    @Override public List<Vehicule> listerbytarifbe(BigDecimal t)               { return vehiculeRepository.findByTarifJournalierGreaterThanEqual(t); }
    @Override public List<Vehicule> listerbytarifbetween(BigDecimal t, BigDecimal t1) { return vehiculeRepository.findByTarifJournalierBetween(t, t1); }

    // ───── Tris (repo methods 13-15, 16) ─────
    @Override public List<Vehicule> ordertarifasc()                                    { return vehiculeRepository.findAllByOrderByTarifJournalierAsc(); }
    @Override public List<Vehicule> ordertarifdesc()                                   { return vehiculeRepository.findAllByOrderByTarifJournalierDesc(); }
    @Override public List<Vehicule> listerbymarqueOrderByTarifCroissant(String marque)  { return vehiculeRepository.findAllByMarqueOrderByTarifJournalierAsc(marque); }
    @Override public List<Vehicule> listerbymarqueTarifDepasse(String marque, BigDecimal t) { return vehiculeRepository.findByMarqueAndTarifJournalierGreaterThan(marque, t); }

    // ───── Combinaisons (repo methods 17-21) ─────
    @Override public List<Vehicule> listerParModeleOuMarque(String modele, String marque) { return vehiculeRepository.findByModeleOrMarque(modele, marque); }
    @Override public List<Vehicule> listerParListeDeMarques(List<String> marques)         { return vehiculeRepository.findByMarqueIn(marques); }
    @Override public List<Vehicule> listerParMarquesNonDansListe(List<String> marques)    { return vehiculeRepository.findByMarqueNotIn(marques); }
    @Override public List<Vehicule> listerParStatut(StatutVehicule statut)                { return vehiculeRepository.findByStatut(statut); }
    @Override public List<Vehicule> listerDisponiblesOrdreTarifCroissant()                { return vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE); }

    // ───── Agence (repo methods 22-29) ─────
    @Override public List<Vehicule> listerAppartenantAgence(Long idAgence)              { return vehiculeRepository.findByagenceIdAgence(idAgence); }
    @Override public List<Vehicule> listerAppartenantAgenceParVille(String ville)       { return vehiculeRepository.findByagenceVille(ville); }
    @Override public List<Vehicule> listerAppartenantAgenceNomContient(String nom)      { return vehiculeRepository.findByagenceNomContaining(nom); }
    @Override public List<Vehicule> listerAppartenantAgenceMarque(Long idAgence, String marque) { return vehiculeRepository.findByagenceIdAgenceAndMarque(idAgence, marque); }
    @Override public List<Vehicule> listerSansAgence()                                  { return vehiculeRepository.findByagenceIsNull(); }
    @Override public List<Vehicule> listerAffectesAgence()                              { return vehiculeRepository.findByagenceIsNotNull(); }
    @Override public Long compterParAgence(Long idAgence)                               { return vehiculeRepository.countByAgenceIdAgence(idAgence); }
    @Override public boolean existeParAgence(Long idAgence)                             { return vehiculeRepository.existsByAgenceIdAgence(idAgence); }


}
package tn.esprit.spring.autolocnasriayari.repository;

import org.springframework.data.repository.CrudRepository;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.StatutVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface VehiculeRepository extends CrudRepository<Vehicule, Long> {
    //.1
    List<Vehicule> findByMarque(String marque);
    //2
    List<Vehicule> findByMarqueContains(String marque);
    //3
    List<Vehicule> findByMarqueStartingWith(String m);
    //4
    List<Vehicule> findByMarqueEndingWith(String m);
    //5
    List<Vehicule> findByMarqueIgnoreCase(String marque);
    //6
    List<Vehicule> findByModele(String model);
    //7
    Boolean existsByImmatriculation(String im);
    //8
    Long countByMarque(String marque);
    //9
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);
    //10
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);
    //11
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);
    //12
    List<Vehicule> findByTarifJournalierBetween(BigDecimal tarifMin, BigDecimal tarifMax);
    //13
    List<Vehicule> findAllByOrderByTarifJournalierAsc();
    //14
    List<Vehicule> findAllByOrderByTarifJournalierDesc();
    //15
    List<Vehicule> findAllByMarqueOrderByTarifJournalierAsc(String marque);
    //16
    List<Vehicule> findByMarqueAndTarifJournalierGreaterThan(String marque, BigDecimal tarif);
    //17
    List<Vehicule> findByModeleOrMarque(String modele, String marque);
    //18
    List<Vehicule> findByMarqueIn(List<String> marques);
    //19
    List<Vehicule> findByMarqueNotIn(List<String> marques);
    //20
    List<Vehicule> findByStatut(StatutVehicule statut);
    //21
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);
    //22
    List<Vehicule> findByagenceIdAgence(Long idAgence);
    //23
    List<Vehicule> findByagenceVille(String ville);
    //24
    List<Vehicule> findByagenceNomContaining(String nom);
    //25
    List<Vehicule> findByagenceIdAgenceAndMarque(Long idAgence, String marque);
    //26
    List<Vehicule> findByagenceIsNull();
    //27
    List<Vehicule> findByagenceIsNotNull();
    //28
    Long countByAgenceIdAgence(Long idAgence);
    //29
    boolean existsByAgenceIdAgence(Long idAgence);
    //30
    Vehicule findByImmatriculationAndMarqueAndCategorie(String im, String marque, CategorieVehicule cv);

}

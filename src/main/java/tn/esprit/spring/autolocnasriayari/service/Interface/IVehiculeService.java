package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.StatutVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {
    Vehicule creer(Vehicule vehicule);
    Vehicule obtenirParId(Long id);
    List<Vehicule> listerTous();
    Vehicule mettreAJour(Vehicule vehicule);
    void supprimer(Long id);
    void vehiculeEquipement(Long idVehicule, Long idEquipement);
    Vehicule desaffecterEquipementVehicule(Long idVehicule, Long idEquipement);
    List<Vehicule> listerbymarque(String marque);
    List<Vehicule> listerbycontain(String marque);
    List<Vehicule> liststartwith(String marque);
    List<Vehicule> listendwith(String marque);
    List<Vehicule> listerbymarquecase(String marque);
    List<Vehicule> listerbymodel(String model);
    boolean existebymatricule(String im);
    Long countbymarque(String im);
    List<Vehicule> listerbytarifbig(BigDecimal t);
    List<Vehicule> listerbytarifsmall(BigDecimal t);
    List<Vehicule> listerbytarifbe(BigDecimal t);
    List<Vehicule> listerbytarifbetween(BigDecimal t, BigDecimal t1);
    List<Vehicule> ordertarifasc();
    List<Vehicule> ordertarifdesc();

    List<Vehicule> listerbymarqueOrderByTarifCroissant(String marque);
    List<Vehicule> listerbymarqueTarifDepasse(String marque, BigDecimal t);
    List<Vehicule> listerParModeleOuMarque(String modele, String marque);
    List<Vehicule> listerParListeDeMarques(List<String> marques);
    List<Vehicule> listerParMarquesNonDansListe(List<String> marques);
    List<Vehicule> listerParStatut(StatutVehicule statut);
    List<Vehicule> listerDisponiblesOrdreTarifCroissant();
    List<Vehicule> listerAppartenantAgence(Long idAgence);
    List<Vehicule> listerAppartenantAgenceParVille(String ville);
    List<Vehicule> listerAppartenantAgenceNomContient(String nom);
    List<Vehicule> listerAppartenantAgenceMarque(Long idAgence, String marque);
    List<Vehicule> listerSansAgence();
    List<Vehicule> listerAffectesAgence();
    Long compterParAgence(Long idAgence);
    boolean existeParAgence(Long idAgence);

}

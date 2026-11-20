package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.Equipement;

import java.util.List;

public interface IEquipementService {
    Equipement creer(Equipement equipement);

    Equipement obtenirParId(Long id);

    List<Equipement> listerTous();

    Equipement mettreAJour(Equipement equipement);

    void supprimer(Long id);


}

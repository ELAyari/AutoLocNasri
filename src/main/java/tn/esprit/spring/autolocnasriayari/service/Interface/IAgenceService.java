package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.Agence;

import java.util.List;

public interface IAgenceService {
    Agence creer(Agence agence);

    Agence obtenirParId(Long id);

    List<Agence> listerTous();

    Agence mettreAJour(Agence agence);

    void supprimer(Long id);
}

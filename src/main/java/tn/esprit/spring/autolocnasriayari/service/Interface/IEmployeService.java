package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.Employe;

import java.util.List;

public interface IEmployeService {
    Employe creer(Employe employee);

    Employe obtenirParId(Long id);

    List<Employe> listerTous();

    Employe mettreAJour(Employe employee);

    void supprimer(Long id);
    Employe employeAgence(Long idAgence , Long idEmploye);
}

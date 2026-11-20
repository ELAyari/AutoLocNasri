package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.entity.Maintenance;

import java.util.List;

public interface IMaintenanceService {

    Maintenance creer(Maintenance maintenance);

    Maintenance obtenirParId(Long id);

    List<Maintenance> listerTous();

    Maintenance mettreAJour(Maintenance maintenance);

    void supprimer(Long id);
    Maintenance vehiculeMaintenance(Long idMain , Long idVehicule);
}

package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.Maintenance;
import tn.esprit.spring.autolocnasriayari.entity.Vehicule;
import tn.esprit.spring.autolocnasriayari.repository.MaintenanceRepository;
import tn.esprit.spring.autolocnasriayari.repository.VehiculeRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IMaintenanceService;

import java.util.List;
@Service
@Transactional
@AllArgsConstructor
public class MaintenanceServiceIMPL implements IMaintenanceService {
    MaintenanceRepository maintenanceRepository;
    VehiculeRepository vehiculeRepository;
    @Override
    public Maintenance creer(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    public Maintenance obtenirParId(Long id) {
        return maintenanceRepository.findById(id).orElse(null);
    }

    @Override
    public List<Maintenance> listerTous() {
        return (List<Maintenance>) maintenanceRepository.findAll();
    }

    @Override
    public Maintenance mettreAJour(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    public void supprimer(Long id) {
    maintenanceRepository.deleteById(id);
    }

    @Override
    public Maintenance vehiculeMaintenance(Long idMain, Long idVehicule) {
        Maintenance maintenance = maintenanceRepository.findById(idMain).orElse(null);
        Vehicule vehicule = vehiculeRepository.findById(idVehicule).orElse(null);
        assert maintenance !=null;
        maintenance.setVehicule(vehicule);
        return maintenanceRepository.save(maintenance);
    }
}

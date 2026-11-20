package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.Maintenance;
import tn.esprit.spring.autolocnasriayari.service.Interface.IMaintenanceService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/main")
public class MaintenanceController {
    IMaintenanceService maintenanceService ;
    @PostMapping("/add")
    public Maintenance creer(@RequestBody Maintenance maintenance) {
        return maintenanceService.creer(maintenance);
    }
    @GetMapping("/search/{id}")
    public Maintenance obtenirParId(@PathVariable Long id) {
        return maintenanceService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Maintenance> listerTous() {
        return maintenanceService.listerTous();
    }
    @PutMapping("/update")
    public Maintenance mettreAJour(@RequestBody Maintenance maintenance) {
        return maintenanceService.mettreAJour(maintenance);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        maintenanceService.supprimer(id);
    }
    @PutMapping("/update/{idMain}/{idVehicule}")
    public Maintenance vehiculeMaintenance(@PathVariable Long idMain, @PathVariable Long idVehicule)
    {
      return  maintenanceService.vehiculeMaintenance(idMain,idVehicule);
    }
}

package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.Equipement;
import tn.esprit.spring.autolocnasriayari.service.Interface.IEquipementService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/eq")
public class EquipementController {
    IEquipementService equipementService ;
    @PostMapping("/add")
    public Equipement creer(@RequestBody Equipement equipement) {
        return equipementService.creer(equipement);
    }
    @GetMapping("/search/{id}")
    public Equipement obtenirParId(@PathVariable Long id) {
        return equipementService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Equipement> listerTous() {
        return equipementService.listerTous();
    }
    @PutMapping("/update")
    public Equipement mettreAJour(@RequestBody Equipement equipement) {
        return equipementService.mettreAJour(equipement);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        equipementService.supprimer(id);
    }

}

package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
import tn.esprit.spring.autolocnasriayari.service.Interface.IAgenceService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/agence")
public class AgenceController {
    IAgenceService agenceService;
    @PostMapping("/add")
    public Agence creer(@RequestBody Agence agence) {
        return agenceService.creer(agence);
    }
    @GetMapping("/search/{id}")
    public Agence obtenirParId(@PathVariable Long id) {
        return agenceService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Agence> listerTous() {
        return agenceService.listerTous();
    }
    @PutMapping("/update")
    public Agence mettreAJour(@RequestBody Agence agence) {
        return agenceService.mettreAJour(agence);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        agenceService.supprimer(id);
    }
}

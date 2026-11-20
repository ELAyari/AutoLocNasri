package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.Paiement;
import tn.esprit.spring.autolocnasriayari.service.Interface.IPaiementService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/paiement")
public class PaiementController {
    IPaiementService paiementService ;
    @PostMapping("/add")
    public Paiement creer(@Validated @RequestBody Paiement paiement) {
        return paiementService.creer(paiement);
    }
    @GetMapping("/search/{id}")
    public Paiement obtenirParId(@PathVariable Long id) {
        return paiementService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Paiement> listerTous() {
        return paiementService.listerTous();
    }
    @PutMapping("/update")
    public Paiement mettreAJour(@RequestBody Paiement paiement) {
        return paiementService.mettreAJour(paiement);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        paiementService.supprimer(id);
    }
}

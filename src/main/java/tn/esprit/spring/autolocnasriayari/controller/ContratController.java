package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.spring.autolocnasriayari.entity.Contrat;
import tn.esprit.spring.autolocnasriayari.service.Interface.IContratService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/contrat")
public class ContratController {
    IContratService contratService ;
    @PostMapping("/add")
    public Contrat creer(@RequestBody Contrat contrat) {
        return contratService.creer(contrat);
    }
    @GetMapping("/search/{id}")
    public Contrat obtenirParId(@PathVariable Long id) {
        return contratService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Contrat> listerTous() {
        return contratService.listerTous();
    }
    @PutMapping("/update")
    public Contrat mettreAJour(@RequestBody Contrat contrat) {
        return contratService.mettreAJour(contrat);
    }
    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        contratService.supprimer(id);
    }
}

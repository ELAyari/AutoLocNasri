package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.entity.Employe;
import tn.esprit.spring.autolocnasriayari.service.Interface.IEmployeService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/employe")
public class EmployeController {
    IEmployeService employeService ;
    @PostMapping("/add")
    public Employe creer(@Validated @RequestBody Employe employee) {
        return employeService.creer(employee);
    }
    @GetMapping("/search/{id}")
    public Employe obtenirParId(@PathVariable Long id) {
        return employeService.obtenirParId(id);
    }
    @GetMapping("/list")
    public List<Employe> listerTous() {
        return employeService.listerTous();
    }
    @PutMapping("/update")
    public Employe mettreAJour(@RequestBody Employe employee) {
        return employeService.mettreAJour(employee);
    }
    @DeleteMapping ("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        employeService.supprimer(id);
    }
    @PutMapping("/update/{idAgence}/{idEmploye}")
    public void employeAgence(@PathVariable Long idAgence ,@PathVariable Long idEmploye) {
        employeService.employeAgence(idAgence,idEmploye);
    }

}

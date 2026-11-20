package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
import tn.esprit.spring.autolocnasriayari.entity.Employe;
import tn.esprit.spring.autolocnasriayari.repository.AgenceRepository;
import tn.esprit.spring.autolocnasriayari.repository.EmployeRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IEmployeService;

import java.util.List;
@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class EmployeServiceIMPL implements IEmployeService {
    EmployeRepository employeRepository ;
    AgenceRepository agenceRepository;

    @Override
    public Employe creer(Employe employee) {
        return employeRepository.save(employee);
    }

    @Override
    public Employe obtenirParId(Long id) {
        return employeRepository.findById(id).orElse(null);
    }

    @Override
    public List<Employe> listerTous() {
        return (List<Employe>) employeRepository.findAll();
    }

    @Override
    public Employe mettreAJour(Employe employee) {
        return employeRepository.save(employee);
    }

    @Override
    public void supprimer(Long id) {
    employeRepository.deleteById(id);
    }

    @Override
    public Employe employeAgence(Long idAgence, Long idEmploye) {
       Employe employe = employeRepository.findById(idEmploye).orElse(null);
        Agence agence =agenceRepository.findById(idAgence).orElse(null);
        assert employe !=null ;
        employe.setAgence(agence);

    return employeRepository.save(employe);

    }
}

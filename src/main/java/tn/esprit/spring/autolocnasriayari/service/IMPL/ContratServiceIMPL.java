package tn.esprit.spring.autolocnasriayari.service.IMPL;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.spring.autolocnasriayari.entity.Contrat;
import tn.esprit.spring.autolocnasriayari.repository.ContratRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IContratService;

import java.util.List;
@Service
@Transactional
@AllArgsConstructor
public class ContratServiceIMPL implements IContratService {
    ContratRepository contratRepository;
    @Override
    public Contrat creer(Contrat contrat) {
        return contratRepository.save(contrat);
    }

    @Override
    public Contrat obtenirParId(Long id) {
        return contratRepository.findById(id).orElse(null);
    }

    @Override
    public List<Contrat> listerTous() {
        return (List<Contrat>) contratRepository.findAll();
    }

    @Override
    public Contrat mettreAJour(Contrat contrat) {
        return contratRepository.save(contrat);
    }

    @Override
    public void supprimer(Long id) {
    contratRepository.deleteById(id);
    }
}

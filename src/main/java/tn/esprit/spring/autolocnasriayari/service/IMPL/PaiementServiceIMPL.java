package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.Paiement;
import tn.esprit.spring.autolocnasriayari.repository.PaiementRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IPaiementService;

import java.util.List;
@Service
@Transactional
@AllArgsConstructor
public class PaiementServiceIMPL implements IPaiementService {
    PaiementRepository paiementRepository ;
    @Override
    public Paiement creer(Paiement paiement) {
        return paiementRepository.save(paiement);
    }

    @Override
    public Paiement obtenirParId(Long id) {
        return paiementRepository.findById(id).orElse(null);
    }

    @Override
    public List<Paiement> listerTous() {
        return (List<Paiement>) paiementRepository.findAll();
    }

    @Override
    public Paiement mettreAJour(Paiement paiement) {
        return paiementRepository.save(paiement);
    }

    @Override
    public void supprimer(Long id) {
    paiementRepository.deleteById(id);
    }
}

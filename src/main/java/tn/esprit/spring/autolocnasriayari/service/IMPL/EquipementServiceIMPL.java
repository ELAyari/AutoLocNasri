package tn.esprit.spring.autolocnasriayari.service.IMPL;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.autolocnasriayari.entity.Equipement;
import tn.esprit.spring.autolocnasriayari.repository.EquipementRepository;
import tn.esprit.spring.autolocnasriayari.repository.VehiculeRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IEquipementService;

import java.util.List;
@Service
@Transactional
@AllArgsConstructor
public class EquipementServiceIMPL implements IEquipementService {
    EquipementRepository equipementRepository;
    VehiculeRepository vehiculeRepository ;
    @Override
    public Equipement creer(Equipement equipement) {
        return equipementRepository.save(equipement);
    }

    @Override
    public Equipement obtenirParId(Long id) {
        return equipementRepository.findById(id).orElse(null);
    }

    @Override
    public List<Equipement> listerTous() {
        return (List<Equipement>) equipementRepository.findAll() ;
    }

    @Override
    public Equipement mettreAJour(Equipement equipement) {
        return equipementRepository.save(equipement);
    }

    @Override
    public void supprimer(Long id) {
        equipementRepository.deleteById(id);
    }


}

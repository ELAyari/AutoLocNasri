package tn.esprit.spring.autolocnasriayari.service.IMPL;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.spring.autolocnasriayari.dto.ClientDTO;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.repository.ClientRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IClientService;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class ClientServiceIMPL implements IClientService {
    ClientRepository clientRepository;

    @Override
    public Client creer(Client client) {
        log.info("l'ajoute effectuer avec success");
        return clientRepository.save(client);
    }

    @Override
    public Client obtenirParId(Long id) {
        return clientRepository.findById(id).orElse(null);
    }

    @Override
    public List<Client> listerTous() {
        return (List<Client>) clientRepository.findAll();
    }

    @Override
    public Client mettreAJour(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public void supprimer(Long id) {
        clientRepository.deleteById(id);
    }

    @Override
    public List<Client> byNom(String n, String p, String m, CategorieVehicule c) {
        return clientRepository.findByNomAndPrenomAndReservationsVehiculeMarqueAndReservationsVehiculeCategorie(n, p, m, c);
    }

    @Override
    public List<ClientDTO> byCriteria(String n, String p, String m, CategorieVehicule c) {
        return clientRepository.findClientsByCriteria(n, p, m, c);
    }
}
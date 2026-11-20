package tn.esprit.spring.autolocnasriayari.service.Interface;

import tn.esprit.spring.autolocnasriayari.dto.ClientDTO;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;

import java.util.List;

public interface IClientService {
    Client creer(Client client);

    Client obtenirParId(Long id);

    List<Client> listerTous();

    Client mettreAJour(Client client);

    void supprimer(Long id);

    List<Client> byNom(String n, String p, String m, CategorieVehicule c);
    List<ClientDTO> byCriteria(String n, String p, String m, CategorieVehicule c);
}
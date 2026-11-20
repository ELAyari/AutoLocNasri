package tn.esprit.spring.autolocnasriayari.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.dto.ClientDTO;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.mapper.ClientMapper;
import tn.esprit.spring.autolocnasriayari.service.Interface.IClientService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/client")
public class ClientController {
    IClientService clientService;
    ClientMapper clientMapper;

    @PostMapping("/add")
    public ClientDTO creer(@RequestBody Client client) {
        return clientMapper.toDto(clientService.creer(client));
    }

    @GetMapping("/search/{id}")
    public ClientDTO obtenirParId(@PathVariable Long id) {
        return clientMapper.toDto(clientService.obtenirParId(id));
    }

    @GetMapping("/list")
    public List<ClientDTO> listerTous() {
        return clientMapper.toDtoList(clientService.listerTous());
    }

    @PutMapping("/update")
    public ClientDTO mettreAJour(@RequestBody Client client) {
        return clientMapper.toDto(clientService.mettreAJour(client));
    }

    @DeleteMapping("/delete/{id}")
    public void supprimer(@PathVariable Long id) {
        clientService.supprimer(id);
    }

    @GetMapping("/listClient/{n}/{p}/{m}/{c}")
    public List<ClientDTO> byNom(@PathVariable String n, @PathVariable String p, @PathVariable String m, @PathVariable CategorieVehicule c) {
        return clientMapper.toDtoList(clientService.byNom(n, p, m, c));
    }

    @GetMapping("/Critera/{n}/{p}/{m}/{c}")
    public List<ClientDTO> byCritera(@PathVariable String n, @PathVariable String p, @PathVariable String m, @PathVariable CategorieVehicule c) {
        return clientService.byCriteria(n, p, m, c);
    }
}
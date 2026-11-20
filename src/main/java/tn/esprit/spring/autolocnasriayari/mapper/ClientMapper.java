package tn.esprit.spring.autolocnasriayari.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.spring.autolocnasriayari.dto.ClientDTO;
import tn.esprit.spring.autolocnasriayari.entity.Client;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientDTO toDto(Client client);

    List<ClientDTO> toDtoList(List<Client> clients);

    @Mapping(target = "idClient", ignore = true)
    @Mapping(target = "numPermis", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientDTO dto);
}
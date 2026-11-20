package tn.esprit.spring.autolocnasriayari.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import tn.esprit.spring.autolocnasriayari.dto.ClientDTO;
import tn.esprit.spring.autolocnasriayari.entity.CategorieVehicule;
import tn.esprit.spring.autolocnasriayari.entity.Client;

import java.util.List;

public interface ClientRepository extends CrudRepository<Client, Long> {
    @Query("""
    SELECT new tn.esprit.spring.autolocnasriayari.dto.ClientDTO(
        c.nom,
        c.prenom,
        c.email,
        c.telephone
    )
    FROM Client c
    JOIN c.reservations r
    JOIN r.vehicule v
    WHERE c.nom = :nom
      AND c.prenom = :prenom      AND v.marque = :marque
      AND v.categorie = :categorie
    """)
    List<ClientDTO> findClientsByCriteria(
            @Param("nom") String nom,
            @Param("prenom") String prenom,
            @Param("marque") String marque,
            @Param("categorie") CategorieVehicule categorie
    );

    List<Client> findByNomAndPrenomAndReservationsVehiculeMarqueAndReservationsVehiculeCategorie(
            String nom, String prenom, String marque, CategorieVehicule categorieVehicule
    );
}
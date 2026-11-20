package tn.esprit.spring.autolocnasriayari.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
@Repository
public interface AgenceRepository extends CrudRepository <Agence ,Long > {

}

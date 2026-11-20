package tn.esprit.spring.autolocnasriayari.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.spring.autolocnasriayari.entity.Employe;
@Repository
public interface EmployeRepository extends CrudRepository <Employe,Long> {
}

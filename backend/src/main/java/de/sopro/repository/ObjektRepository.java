package de.sopro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.entity.Account;
import de.sopro.model.entity.Objekt;


public interface ObjektRepository extends CrudRepository<Objekt, Integer>{
    List<Objekt> findAll();
    List<Objekt> findByAccount(Account account);
    List<Objekt> findByGlobal(boolean global);
    Optional<Objekt> findByRevision(Objekt aktuelleVersion);

}
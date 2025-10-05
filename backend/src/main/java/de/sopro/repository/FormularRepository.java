package de.sopro.repository;

import de.sopro.model.entity.Formular;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;


public interface FormularRepository extends CrudRepository<Formular, Integer> {
	Optional<Formular> findByName(String name);
}
package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.entity.Reporter;

import java.util.Optional;


public interface ReporterRepository extends CrudRepository<Reporter, Integer>{
Optional<Reporter> findByEmail(String name);
}
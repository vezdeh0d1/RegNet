package de.sopro.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.entity.Account;
import de.sopro.model.entity.Admin;


public interface AdminRepository extends CrudRepository<Admin, Integer>{
    Optional<Account> findByEmail(String email);
}

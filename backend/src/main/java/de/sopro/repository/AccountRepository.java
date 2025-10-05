package de.sopro.repository;

import org.springframework.data.repository.CrudRepository;

import de.sopro.model.entity.Account;

import java.util.Optional;


public interface AccountRepository extends CrudRepository<Account, Integer>{
    Account findByAccountID(int accountID);
    Optional<Account> findByEmail(String email);
}

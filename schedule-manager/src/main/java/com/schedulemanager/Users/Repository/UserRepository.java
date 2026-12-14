package com.schedulemanager.Users.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.schedulemanager.Users.Entity.ProfissionalAccount;
import java.util.List;


public interface UserRepository extends JpaRepository <ProfissionalAccount, Long> {

    Optional<ProfissionalAccount> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

}

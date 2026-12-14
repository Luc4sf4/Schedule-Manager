package com.schedulemanager.Company.Repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.schedulemanager.Company.Entity.Company;

public interface ComapanyRepository extends JpaRepository<Company, Long> {

    // Serializa reservas concorrentes da mesma empresa para evitar colisões simultâneas.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select company from Company company where company.id = :id")
    Optional<Company> findByIdForUpdate(@Param("id") Long id);
}

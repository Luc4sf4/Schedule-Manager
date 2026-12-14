package com.schedulemanager.Services.Repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.schedulemanager.Services.Entity.AppointmentService;

public interface AppointmentServiceRepository extends JpaRepository<AppointmentService, Long> {

    Optional<AppointmentService> findByIdAndCompany_IdAndActiveTrue(Long id, Long companyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select offeredService from AppointmentService offeredService where offeredService.id = :id")
    Optional<AppointmentService> findByIdForUpdate(@Param("id") Long id);
}

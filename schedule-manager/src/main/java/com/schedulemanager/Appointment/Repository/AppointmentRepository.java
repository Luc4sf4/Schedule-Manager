package com.schedulemanager.Appointment.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Entity.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByOfferedService_Id(Long offeredServiceId);

    // O lock mantém a empresa reservada durante a validação e gravação do agendamento.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select appointment from Appointment appointment where appointment.id = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") Long id);

    // Intervalos se cruzam quando um começa antes do outro terminar e termina depois dele começar.
    @Query("""
        select appointment from Appointment appointment
        where appointment.company.id = :companyId
          and appointment.startAt < :rangeEnd
          and appointment.endAt > :rangeStart
          and appointment.status <> :ignoredStatus
        """)
    List<Appointment> findOverlapping(
        @Param("companyId") Long companyId,
        @Param("rangeStart") LocalDateTime rangeStart,
        @Param("rangeEnd") LocalDateTime rangeEnd,
        @Param("ignoredStatus") AppointmentStatus ignoredStatus
    );
}

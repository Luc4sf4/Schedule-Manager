package com.schedulemanager.Payment.Repository;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.schedulemanager.Payment.Entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByAppointment_Id(Long appointmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from Payment payment where payment.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") Long id);

    @Query("select sum(payment.amount) from Payment payment where payment.appointment.id = :appointmentId")
    BigDecimal sumAmountsForAppointment(@Param("appointmentId") Long appointmentId);
}

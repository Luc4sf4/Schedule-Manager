package com.schedulemanager.Availability.Repository;

import java.time.DayOfWeek;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.schedulemanager.Availability.Entity.Availability;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findAllByCompany_IdAndDayOfWeekAndActiveTrue(
        Long companyId,
        DayOfWeek dayOfWeek
    );
}

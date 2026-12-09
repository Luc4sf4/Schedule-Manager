package com.schedulemanager.Company.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.schedulemanager.Company.Entity.Company;

public interface ComapanyRepository extends JpaRepository<Company, Long> {


}

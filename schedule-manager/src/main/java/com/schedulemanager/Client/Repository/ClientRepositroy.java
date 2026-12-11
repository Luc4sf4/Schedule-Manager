package com.schedulemanager.Client.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.schedulemanager.Client.Entity.Client;

@Repository
public interface ClientRepositroy extends JpaRepository<Client, Long>{

}

package com.chubb.FlightService.repository;

import com.chubb.FlightService.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    // We will add custom methods later if needed
}
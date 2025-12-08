package com.chubb.FlightService.service.impl;

import com.chubb.FlightService.dto.CreateFlightRequest;
import com.chubb.FlightService.dto.CreateFlightResponse;
import com.chubb.FlightService.dto.FlightSummaryResponse;
import com.chubb.FlightService.entity.Flight;
import com.chubb.FlightService.repository.FlightRepository;
import com.chubb.FlightService.service.FlightService;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public CreateFlightResponse createFlight(CreateFlightRequest request) {

        // Basic business validations

        if (request.getArrivalTime().isBefore(request.getDepartureTime())) {
            throw new IllegalArgumentException("Arrival time cannot be before departure time");
        }

        if (request.getAvailableSeats() > request.getTotalSeats()) {
            throw new IllegalArgumentException("Available seats cannot be more than total seats");
        }

        // Map DTO to Entity
        Flight flight = Flight.builder()
                .flightNumber(request.getFlightNumber())
                .airline(request.getAirline())
                .source(request.getSource())
                .destination(request.getDestination())
                .departureTime(request.getDepartureTime())
                .arrivalTime(request.getArrivalTime())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getAvailableSeats())
                .price(request.getPrice())
                .build();

        // Save entity
        Flight saved = flightRepository.save(flight);

        // Build minimal response
        return CreateFlightResponse.builder()
                .id(saved.getId())
                .message("Flight created successfully")
                .build();
    }
    
    @Override
    public List<FlightSummaryResponse> getAllFlights() {

        return flightRepository.findAll()
                .stream()
                .map(flight -> FlightSummaryResponse.builder()
                        .id(flight.getId())
                        .flightNumber(flight.getFlightNumber())
                        .airline(flight.getAirline())
                        .source(flight.getSource())
                        .destination(flight.getDestination())
                        .departureTime(flight.getDepartureTime())
                        .arrivalTime(flight.getArrivalTime())
                        .price(flight.getPrice())
                        .availableSeats(flight.getAvailableSeats())
                        .build()
                )
                .toList();
    }
}
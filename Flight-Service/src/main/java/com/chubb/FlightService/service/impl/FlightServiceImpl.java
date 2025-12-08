package com.chubb.FlightService.service.impl;

import com.chubb.FlightService.dto.CreateFlightRequest;
import com.chubb.FlightService.dto.CreateFlightResponse;
import com.chubb.FlightService.dto.FlightSummaryResponse;
import com.chubb.FlightService.dto.InternalFlightResponse;
import com.chubb.FlightService.entity.Flight;
import com.chubb.FlightService.enums.City;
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
    
    @Override
    public FlightSummaryResponse getFlightById(Long id) {

        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found with ID: " + id));

        return FlightSummaryResponse.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .source(flight.getSource())
                .destination(flight.getDestination())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .price(flight.getPrice())
                .availableSeats(flight.getAvailableSeats())
                .build();
    }
    
    @Override
    public List<FlightSummaryResponse> searchFlights(City source, City destination) {

        if (source == destination) {
            throw new IllegalArgumentException("Source and destination cannot be the same");
        }

        return flightRepository.findBySourceAndDestination(source, destination)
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
    
    @Override
    public InternalFlightResponse getInternalFlightDetails(String flightNumber) {

        Flight flight = flightRepository.findAll().stream()
                .filter(f -> f.getFlightNumber().equalsIgnoreCase(flightNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Flight not found: " + flightNumber));

        return InternalFlightResponse.builder()
                .flightNumber(flight.getFlightNumber())
                .airline(flight.getAirline())
                .source(flight.getSource())
                .destination(flight.getDestination())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .totalSeats(flight.getTotalSeats())
                .availableSeats(flight.getAvailableSeats())
                .price(flight.getPrice())
                .build();
    }
}
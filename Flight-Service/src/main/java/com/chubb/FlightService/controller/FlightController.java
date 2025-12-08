package com.chubb.FlightService.controller;

import com.chubb.FlightService.dto.CreateFlightRequest;
import com.chubb.FlightService.dto.CreateFlightResponse;
import com.chubb.FlightService.dto.FlightSummaryResponse;
import com.chubb.FlightService.dto.InternalFlightResponse;
import com.chubb.FlightService.enums.City;
import com.chubb.FlightService.service.FlightService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<CreateFlightResponse> createFlight(
            @Valid @RequestBody CreateFlightRequest request) {

        CreateFlightResponse response = flightService.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<FlightSummaryResponse>> getAllFlights() {
        List<FlightSummaryResponse> flights = flightService.getAllFlights();
        return ResponseEntity.ok(flights);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FlightSummaryResponse> getFlightById(@PathVariable Long id) {
        FlightSummaryResponse response = flightService.getFlightById(id);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/search")
    public ResponseEntity<List<FlightSummaryResponse>> searchFlights(
            @RequestParam City source,
            @RequestParam City destination) {

        List<FlightSummaryResponse> flights = flightService.searchFlights(source, destination);
        return ResponseEntity.ok(flights);
    }
    @GetMapping("/internal/{flightNumber}")
    public ResponseEntity<InternalFlightResponse> getInternalFlight(
            @PathVariable String flightNumber) {

        InternalFlightResponse response =
                flightService.getInternalFlightDetails(flightNumber);

        return ResponseEntity.ok(response);
    }
}
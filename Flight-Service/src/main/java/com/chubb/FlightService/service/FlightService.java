package com.chubb.FlightService.service;

import com.chubb.FlightService.dto.CreateFlightRequest;
import com.chubb.FlightService.dto.CreateFlightResponse;
import com.chubb.FlightService.dto.FlightSummaryResponse;

import java.util.List;

public interface FlightService {

    CreateFlightResponse createFlight(CreateFlightRequest request);

    List<FlightSummaryResponse> getAllFlights();
}
package com.chubb.FlightService.service;

import com.chubb.FlightService.dto.CreateFlightRequest;
import com.chubb.FlightService.dto.CreateFlightResponse;

public interface FlightService {

    CreateFlightResponse createFlight(CreateFlightRequest request);
}
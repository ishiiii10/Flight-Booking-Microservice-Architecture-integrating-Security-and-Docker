package com.chubb.BookingService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Placeholder client for now, we'll add correct response DTO later
@FeignClient(name = "flight-service")
public interface FlightClient {

    @GetMapping("/internal/flights/{flightNumber}")
    Object getFlightDetails(@PathVariable String flightNumber);
}
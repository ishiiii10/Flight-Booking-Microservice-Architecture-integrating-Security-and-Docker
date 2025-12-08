package com.chubb.BookingService.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.chubb.BookingService.dto.BookingSummaryResponse;
import com.chubb.BookingService.dto.CancelBookingResponse;
import com.chubb.BookingService.dto.CreateBookingRequest;
import com.chubb.BookingService.dto.CreateBookingResponse;
import com.chubb.BookingService.entity.Booking;
import com.chubb.BookingService.service.BookingService;

@RestController
@RequestMapping("/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // CREATE BOOKING
    @PostMapping
    public ResponseEntity<CreateBookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request) {

        CreateBookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(201).body(response);
    }

    // GET BOOKING BY PNR
    @GetMapping("/{pnr}")
    public ResponseEntity<BookingSummaryResponse> getBooking(@PathVariable String pnr) {
        BookingSummaryResponse booking = bookingService.getBookingByPnr(pnr);
        return ResponseEntity.ok(booking);
    }

    // 🚨 NEW CANCEL URL so we are SURE we hit this method
    @DeleteMapping("/cancel/{pnr}")
    public ResponseEntity<CancelBookingResponse> cancelBooking(@PathVariable String pnr) {
        CancelBookingResponse response = bookingService.cancelBooking(pnr);
        return ResponseEntity.ok(response);
    }
}
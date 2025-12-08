package com.chubb.BookingService.service;

import com.chubb.BookingService.dto.BookingSummaryResponse;
import com.chubb.BookingService.dto.CancelBookingResponse;
import com.chubb.BookingService.dto.CreateBookingRequest;
import com.chubb.BookingService.dto.CreateBookingResponse;
import com.chubb.BookingService.entity.Booking;

public interface BookingService {

    CreateBookingResponse createBooking(CreateBookingRequest request);

    BookingSummaryResponse getBookingByPnr(String pnr);

    CancelBookingResponse cancelBooking(String pnr);
}
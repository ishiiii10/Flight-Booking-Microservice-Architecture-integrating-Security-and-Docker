package com.chubb.BookingService.service.impl;

import lombok.RequiredArgsConstructor;



import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.chubb.BookingService.client.FlightClient;
import com.chubb.BookingService.dto.BookingSummaryResponse;
import com.chubb.BookingService.dto.CancelBookingResponse;
import com.chubb.BookingService.dto.CreateBookingRequest;
import com.chubb.BookingService.dto.CreateBookingResponse;
import com.chubb.BookingService.entity.Booking;
import com.chubb.BookingService.enums.Booking_Status;
import com.chubb.BookingService.exception.BookingAlreadyCancelledException;
import com.chubb.BookingService.exception.BookingNotFoundException;
import com.chubb.BookingService.repository.BookingRepository;
import com.chubb.BookingService.service.BookingService;
import com.chubb.BookingService.util.PnrGenerator;

import org.springframework.amqp.rabbit.core.RabbitTemplate;


@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final FlightClient flightClient;
 // at class level
    private final RabbitTemplate rabbitTemplate;

    @Override
    public CreateBookingResponse createBooking(CreateBookingRequest request) {

        // 1. Check duplicate booking
        boolean exists = bookingRepository.existsByFlightNumberAndTravelDateAndPassengerNameAndStatusIn(
                request.getFlightNumber(),
                request.getTravelDate(),
                request.getPassengerName(),
                java.util.List.of(Booking_Status.CONFIRMED, Booking_Status.PENDING, Booking_Status.CANCELLED)
        );

        if (exists) {
            throw new RuntimeException("Duplicate booking found for same passenger and flight");
        }

        // 2. Fetch flight details using Feign
        var flightDetails = flightClient.getFlightDetails(request.getFlightNumber());

        if (flightDetails == null) {
            throw new RuntimeException("Unable to fetch flight details");
        }

        // 3. Check available seats
        if (flightDetails.getAvailableSeats() < request.getSeatsBooked()) {
            throw new RuntimeException("Insufficient seats available");
        }

        // 4. Generate PNR
        String pnr = PnrGenerator.generatePNR();

        // 5. Create booking entity
        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setFlightNumber(request.getFlightNumber());
        booking.setTravelDate(request.getTravelDate());
        booking.setPassengerName(request.getPassengerName());
        booking.setGender(request.getGender());
        booking.setMealType(request.getMealType());
        booking.setTripType(request.getTripType());
        booking.setSeatsBooked(request.getSeatsBooked());
        booking.setContactEmail(request.getContactEmail());
        booking.setStatus(Booking_Status.CONFIRMED);

        // 6. Save to DB
        bookingRepository.save(booking);
        
        

        // 7. Return minimal response
        return CreateBookingResponse.builder()
                .pnr(pnr)
                .message("Booking created successfully")
                .build();
    }

    @Override
    public BookingSummaryResponse getBookingByPnr(String pnr) {

        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new BookingNotFoundException(pnr));

        return BookingSummaryResponse.builder()
                .pnr(booking.getPnr())
                .status(booking.getStatus())
                .flightNumber(booking.getFlightNumber())
                .travelDate(booking.getTravelDate())
                .passengerName(booking.getPassengerName())
                .seatsBooked(booking.getSeatsBooked())
                .build();
    }

    @Override
    public CancelBookingResponse cancelBooking(String pnr) {

        // 1. Find booking or throw 404
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new BookingNotFoundException(pnr));

        // 2. If already cancelled, throw custom exception
        if (booking.getStatus() == Booking_Status.CANCELLED) {
            throw new BookingAlreadyCancelledException(pnr);
        }

        // 3. Mark as cancelled
        booking.setStatus(Booking_Status.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // 4. Build minimal response
        return CancelBookingResponse.builder()
                .pnr(pnr)
                .status("CANCELLED")
                .message("Booking cancelled successfully")
                .build();
    }
}
package com.globalticketing.booking.controller;

import java.util.UUID;

import com.globalticketing.booking.application.BookingCommandService;
import com.globalticketing.booking.application.BookingQueryService;
import com.globalticketing.booking.application.WaitlistService;
import com.globalticketing.booking.dto.BookSeatRequest;
import com.globalticketing.booking.dto.BookSeatResponse;
import com.globalticketing.booking.dto.BookingResponse;
import com.globalticketing.booking.dto.CancelBookingRequest;
import com.globalticketing.booking.dto.CancelBookingResponse;
import com.globalticketing.booking.dto.LockSeatRequest;
import com.globalticketing.booking.dto.LockSeatResponse;
import com.globalticketing.booking.dto.WaitlistRequest;
import com.globalticketing.booking.dto.WaitlistResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Bookings", description = "Seat locking, booking, cancellation, and waitlist APIs")
public class BookingController {

    private final BookingCommandService bookingCommandService;
    private final BookingQueryService bookingQueryService;
    private final WaitlistService waitlistService;

    public BookingController(
            BookingCommandService bookingCommandService,
            BookingQueryService bookingQueryService,
            WaitlistService waitlistService
    ) {
        this.bookingCommandService = bookingCommandService;
        this.bookingQueryService = bookingQueryService;
        this.waitlistService = waitlistService;
    }

    @PostMapping("/lock-seat")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Lock seat", description = "Atomically locks a seat in Redis for five minutes using Lua.")
    public LockSeatResponse lockSeat(@Valid @RequestBody LockSeatRequest request) {
        return bookingCommandService.lockSeat(request);
    }

    @PostMapping("/book")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Book seat", description = "Reserves a lock, simulates payment, and publishes booking-requested.")
    public BookSeatResponse book(@Valid @RequestBody BookSeatRequest request) {
        return bookingCommandService.book(request);
    }

    @PostMapping("/cancel")
    @Operation(summary = "Cancel booking", description = "Cancels a requested or confirmed booking and releases the seat bitmap.")
    public CancelBookingResponse cancel(@Valid @RequestBody CancelBookingRequest request) {
        return bookingCommandService.cancel(request);
    }

    @PostMapping("/waitlist")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Join waitlist", description = "Persists a waitlist entry and appends the user to the Redis waitlist.")
    public WaitlistResponse waitlist(@Valid @RequestBody WaitlistRequest request) {
        return waitlistService.join(request);
    }

    @GetMapping("/booking/{id}")
    @Operation(summary = "Get booking", description = "Returns booking state by id.")
    public BookingResponse getBooking(@PathVariable UUID id) {
        return bookingQueryService.getBooking(id);
    }
}

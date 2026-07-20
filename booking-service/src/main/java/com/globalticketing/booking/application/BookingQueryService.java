package com.globalticketing.booking.application;

import java.util.UUID;

import com.globalticketing.booking.dto.BookingResponse;
import com.globalticketing.booking.mapper.BookingMapper;
import com.globalticketing.booking.repository.BookingRepository;
import com.globalticketing.common.error.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookingQueryService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;

    public BookingQueryService(BookingRepository bookingRepository, BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.bookingMapper = bookingMapper;
    }

    public BookingResponse getBooking(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .map(bookingMapper::toBookingResponse)
                .orElseThrow(() -> ResourceNotFoundException.forId("Booking", bookingId));
    }
}

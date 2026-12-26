package com.saranga.service.impl;


import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingNormalDto;
import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.enums.BookingStatus;

import java.util.List;

public interface IBookingService {
    String requestTheBooking(BookingRequestDto dto);
    List<BookingNormalDto> getCustomerOwnBookings();
    BookingResponseDto getOwnBookingDetails(Integer id);
    String changeStatusBooking(Integer id, BookingStatus status);
}

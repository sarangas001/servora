package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.bookingDtos.RescheduleBookingRequestDto;

public interface IBookingService {
    BookingResponseDto createBooking(BookingRequestDto bookingRequestDto);
    BookingResponseDto getBooking(Integer id);
    PageResponseDto<BookingResponseDto> getMyBookings(Integer pageNo, Integer size);
    String changeStatus(Integer id, String status);
    String resheduleBookings(RescheduleBookingRequestDto requestDto);
}

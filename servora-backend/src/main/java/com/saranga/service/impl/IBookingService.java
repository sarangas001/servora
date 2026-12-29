package com.saranga.service.impl;


import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingNormalDto;
import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.enums.BookingStatus;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDate;
import java.util.List;

public interface IBookingService {
    String requestTheBooking(BookingRequestDto dto);
    List<BookingNormalDto> getCustomerOwnBookings();
    BookingResponseDto getOwnBookingDetails(Integer id);
    String changeStatusBooking(Integer id, BookingStatus status);
    PageResponseDto<BookingNormalDto> getBusinessAllBookings(Integer branchId, String status, LocalDate date, Integer pgNo, Integer size);
}

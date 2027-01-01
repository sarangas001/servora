package com.saranga.service.impl;


import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.*;
import com.saranga.enums.BookingStatus;

import java.time.LocalDate;
import java.util.List;

public interface IBookingService {
    String requestTheBooking(BookingRequestDto dto);
    List<BookingNormalDto> getCustomerOwnBookings();
    BookingResponseDto getOwnBookingDetails(Integer id);
    String changeStatusBooking(Integer id, BookingStatus status);
    PageResponseDto<BookingNormalDto> getBusinessAllBookings(Integer branchId, String status, LocalDate date, Integer pageNo, Integer size);
    String cancelBooking(Integer id);
    String rescheduleBooking(Integer id, BookingRescheduleDto dto);
}

package com.saranga.dto.bookingDtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BookingRequestDto (
        Integer businessId,
        Integer branchId,
        LocalDate date,
        LocalTime startTime,
        String specialNote,
        List<BookingRequestItemDto> bookingItem
) {
}

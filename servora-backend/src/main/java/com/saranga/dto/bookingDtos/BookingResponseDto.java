package com.saranga.dto.bookingDtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BookingResponseDto(
        Integer id, String reference, Integer businessId,
        String businessName, Integer branchId, String branchName,
        LocalDate date, LocalTime startTime, LocalTime endTime,
        String specialNote, List<BookingResponseItemDto> bookingItems
) {
}

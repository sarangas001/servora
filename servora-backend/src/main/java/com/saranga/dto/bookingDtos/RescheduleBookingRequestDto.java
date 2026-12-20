package com.saranga.dto.bookingDtos;

import java.time.LocalDate;
import java.time.LocalTime;

public record RescheduleBookingRequestDto(Integer id, LocalDate date, LocalTime startTime) {
}

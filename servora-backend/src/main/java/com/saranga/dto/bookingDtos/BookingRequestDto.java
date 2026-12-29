package com.saranga.dto.bookingDtos;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BookingRequestDto (
        @NotNull Integer businessId,
        @NotNull Integer branchId,
        @FutureOrPresent @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @Size(max = 255) String specialNote,
        @NotEmpty List<Integer> serviceId
) {
}

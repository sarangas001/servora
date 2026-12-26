package com.saranga.dto.bookingDtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BookingRequestDto (
        @NotNull Integer businessId,
        @NotNull Integer branchId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotBlank String specialNote,
        @NotNull List<Integer> serviceId
) {
}

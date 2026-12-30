package com.saranga.dto.bookingDtos;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRescheduleDto(
        @NotNull @FutureOrPresent LocalDate date,
        @NotNull LocalTime startTime
) {}

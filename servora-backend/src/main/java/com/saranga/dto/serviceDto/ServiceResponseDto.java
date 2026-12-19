package com.saranga.dto.serviceDto;

import com.saranga.entity.ServiceCategory;
import com.saranga.enums.Status;

import java.time.LocalTime;

public record ServiceResponseDto(
        String name, String description, Double price
        , LocalTime duration, Status status, ServiceCategory serviceCategory
) {
}

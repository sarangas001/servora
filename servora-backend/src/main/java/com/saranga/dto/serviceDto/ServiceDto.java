package com.saranga.dto.serviceDto;

import com.saranga.entity.ServiceCategory;

import java.time.LocalTime;

public record ServiceDto
        ( String name, String description, Double price
        , LocalTime duration, String status, Integer serviceCategoryId)
{
}

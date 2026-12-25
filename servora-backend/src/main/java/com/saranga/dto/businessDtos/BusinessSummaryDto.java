package com.saranga.dto.businessDtos;

import com.saranga.enums.Status;

import java.time.LocalDateTime;

public record BusinessSummaryDto
        (
                Integer id,
                String name,
                String description,
                Status status,
                String address,
                LocalDateTime createdAt
        )
{
}

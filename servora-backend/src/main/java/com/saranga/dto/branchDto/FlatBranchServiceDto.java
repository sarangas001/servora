package com.saranga.dto.branchDto;

import com.saranga.enums.Status;

import java.time.LocalTime;

public record FlatBranchServiceDto
        (
                Integer branchId,
                String branchName,
                Integer serviceId,
                String serviceName,
                String description,
                Double price,
                LocalTime duration,
                Status status,
                Integer categoryId,
                String categoryName
        )
{
}

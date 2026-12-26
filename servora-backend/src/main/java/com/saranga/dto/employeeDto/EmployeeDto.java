package com.saranga.dto.employeeDto;

import com.saranga.enums.Status;
import jakarta.validation.constraints.NotNull;

public record EmployeeDto
        (
                Integer id,
                @NotNull Integer userId,
                @NotNull Status status,
                @NotNull Integer branchId
        )
{
}

package com.saranga.dto.employeeDto;

public record EmployeeResponseDto
        (
               Integer id, String name, String profileImageName,
               String profileImageType, byte[] profileData
        )
{
}

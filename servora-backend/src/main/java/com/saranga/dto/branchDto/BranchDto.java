package com.saranga.dto.branchDto;


import com.saranga.dto.serviceDto.ServiceResponseDto;

public record BranchDto(
        Integer id,
        String name,
        String address,
        String phoneNumber,
        Integer businessId,
        ServiceResponseDto service
) {
}

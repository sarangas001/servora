package com.saranga.dto.branchDto;


import com.saranga.dto.serviceDto.ServiceResponseDto;

import java.util.List;

public record BranchDto(
        Integer id,
        String name,
        String address,
        String phoneNumber,
        Integer businessId,
        List<Integer> serviceIds
) {
}

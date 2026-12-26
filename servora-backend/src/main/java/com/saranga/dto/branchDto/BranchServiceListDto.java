package com.saranga.dto.branchDto;

import com.saranga.dto.serviceDto.ServiceResponseDto;

import java.util.List;

public record BranchServiceListDto(
        Integer id,
        String name,
        List<ServiceResponseDto> serviceResponse,
        Integer totalServices
) {

}

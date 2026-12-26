package com.saranga.service.impl;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;

import java.util.List;

public interface IServiceService {
    ServiceResponseDto createService(ServiceDto serviceDto);
    ServiceResponseDto getActiveService(Integer id);
    ServiceResponseDto getService(Integer id);
    ServiceResponseDto updateStatus(Integer id, String status);
    List<ServiceResponseDto> getAllService();
    ServiceResponseDto updateService(Integer id, ServiceDto serviceDto);
    List<ServiceResponseDto> getAllActiveService();
}

package com.saranga.service;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;

import java.util.List;

public interface IServiceService {
    ServiceResponseDto createService(ServiceDto serviceDto);
    ServiceResponseDto getService(Integer id);
    ServiceResponseDto updateStatus(Integer id, String status);
    List<ServiceResponseDto> getAllService();
    ServiceResponseDto updateService(Integer id, ServiceDto serviceDto);
}

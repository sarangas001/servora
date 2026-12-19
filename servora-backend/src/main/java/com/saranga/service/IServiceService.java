package com.saranga.service;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.entity.BService;

import java.util.List;

public interface IServiceService {
    BService createService(ServiceDto serviceDto);
    BService getService(Integer id);
    BService updateStatus(Integer id, String status);
    List<BService> getAllService();
    BService updateService(Integer id, ServiceDto serviceDto);
}

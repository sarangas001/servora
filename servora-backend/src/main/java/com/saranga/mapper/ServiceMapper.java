package com.saranga.mapper;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.ServiceCategory;
import com.saranga.enums.Status;
import org.springframework.stereotype.Component;

@Component
public class ServiceMapper {
    public BService toService(ServiceDto serviceDto, ServiceCategory serviceCategory)
    {
        return new BService(serviceDto.name(),serviceDto.description(),serviceDto.price(),serviceDto.duration(), toStatus(serviceDto.status()), serviceCategory);
    }

    public BService toService(BService service, ServiceDto serviceDto, ServiceCategory serviceCategory)
    {
        service.setName(serviceDto.name());
        service.setDescription(serviceDto.description());
        service.setPrice(serviceDto.price());
        service.setDuration(serviceDto.duration());
        service.setServiceCategory(serviceCategory);
        return service;
    }

    public ServiceResponseDto toServiceResponseDto(BService s)
    {
        ServiceCategory c = s.getServiceCategory();
        return new ServiceResponseDto(s.getId(), s.getName(), s.getDescription(), s.getPrice(),
                s.getDuration(), s.getStatus(),
                c != null ? c.getId() : null,
                c != null ? c.getName() : null
                );
    }

    private Status toStatus(String status)
    {
        return (status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
    }

}

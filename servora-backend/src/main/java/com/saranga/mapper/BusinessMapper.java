package com.saranga.mapper;

import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.entity.Business;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {
    public Business toBusiness(BusinessDto dto)
    {
        return new Business(dto.name(), dto.description(), dto.email(), dto.address(), dto.phoneNumber(), toStatus(dto.status()));
    }

    public Business toBusiness(Business b, BusinessDto dto)
    {
        b.setName(dto.name());
        b.setDescription(dto.description());
        b.setEmail(dto.email());
        b.setAddress(dto.address());
        b.setPhoneNumber(dto.phoneNumber());
        b.setStatus(toStatus(dto.status()));
        return b;
    }

    public BusinessDto toBusinessDto(Business b)
    {
        return new BusinessDto(b.getId(),b.getName(), b.getDescription(), b.getEmail(), b.getAddress(), b.getPhoneNumber(), b.getStatus().toString());
    }

    private Status toStatus(String status) {
        return status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE;
    }
}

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

    private Status toStatus(String status) {
        return status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE;
    }
}

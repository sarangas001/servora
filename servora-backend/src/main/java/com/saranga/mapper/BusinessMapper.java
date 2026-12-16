package com.saranga.mapper;

import com.saranga.dto.usersDto.BusinessDto;
import com.saranga.entity.Business;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {
    public Business toBusiness(BusinessDto dto)
    {
        return new Business(dto.name(), dto.description(), dto.email(), dto.address(), dto.phoneNumber(), dto.status());
    }
}

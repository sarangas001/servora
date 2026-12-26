package com.saranga.mapper;

import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessFullDetailsDto;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BusinessMapper {
    public Business toBusiness(BusinessDto dto, Status status, LocalDateTime createdAt, User user)
    {
        return new Business(dto.id(), dto.name(), dto.description(), dto.email(), dto.address(), dto.phoneNumber(), status, createdAt, user);
    }
    public BusinessDto toBusinessDto(Business b)
    {
        return new BusinessDto(b.getId(), b.getName(), b.getDescription(), b.getEmail(), b.getAddress(), b.getPhoneNumber());
    }
}

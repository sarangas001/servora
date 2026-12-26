package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessFullDetailsDto;
import jakarta.validation.Valid;

import java.util.List;

public interface IBusinessService {
    PageResponseDto<BusinessDetailsDto> getActiveAllBusiness(Integer pageNo, Integer size);
    BusinessDto addBusiness(@Valid BusinessDto businessDto);
    BusinessFullDetailsDto getActiveFullDetailsBusiness(Integer id);
    List<BusinessDto> getAllOwnBusinessDetails();
    BusinessFullDetailsDto getOwnBusinessDetails(Integer id);
    BusinessDto updateBusinessDetails(Integer id, @Valid BusinessDto businessDto);
    String changeTheStatusOfBusiness(Integer businessId, String status);
}

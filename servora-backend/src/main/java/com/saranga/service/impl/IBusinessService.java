package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;

import java.util.List;

public interface IBusinessService {
    String addBusiness(BusinessDto businessDto);
    PageResponseDto<BusinessSummaryDto> getMyAllBusiness(String status, Integer pageNo, Integer size);
    BusinessDto getBusinessDetails(Integer id);
    BusinessDto updateBusinessDetails(Integer id, BusinessDto businessDto);
    String changeTheStatusOfBusiness(Integer id,String status);
    PageResponseDto<ServiceResponseDto> getServiceList(Integer id, String status, Integer pageNo, Integer size);
    String addBusinessList(Integer id, List<Integer> services);
    List<BusinessDto> getAllBusiness();
}

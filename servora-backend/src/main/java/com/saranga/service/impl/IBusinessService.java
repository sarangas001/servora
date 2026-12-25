package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessAllDetailsDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface IBusinessService {
    String addBusiness(BusinessDto businessDto);
    BusinessAllDetailsDto updateBusinessDetails(Integer id, BusinessAllDetailsDto businessDto);
    String changeTheStatusOfBusiness(Integer id,String status);
    PageResponseDto<ServiceResponseDto> getServiceList(Integer id, String status, Integer pageNo, Integer size);
    String addBusinessList(Integer id, List<Integer> services);
    List<BusinessDto> getAllBusiness();
    PageResponseDto<BusinessSummaryDto> getActiveAllBusiness(Integer pageNo, Integer size);
    BusinessDetailsDto getActiveBusinessDetails(Integer id);
    BusinessAllDetailsDto getOwnBusinessDetails(Integer id);
    List<BusinessSummaryDto> getAllOwnBusinessDetails();
}

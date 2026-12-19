package com.saranga.service;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;

public interface IBusinessService {
    String addBusiness(BusinessDto businessDto);
    PageResponseDto<BusinessSummaryDto> getMyAllBusiness(String status, Integer pageNo, Integer size);
    BusinessDto getBusinessDetails(Integer id);
    BusinessDto updateBusinessDetails(Integer id, BusinessDto businessDto);
    String changeTheStatusOfBusiness(Integer id,String status);
}

package com.saranga.service;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;

import java.util.List;

public interface IBusinessService {
    String addBusiness(BusinessDto businessDto);
    PageResponseDto<BusinessSummaryDto> getMyAllBusiness(String status, Integer pageNo, Integer size);
}

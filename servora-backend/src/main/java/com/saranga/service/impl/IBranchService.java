package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.branchDto.BranchServiceListDto;

public interface IBranchService {
    BranchDto createBranch(BranchDto branchDto);
    PageResponseDto<BranchDto> getAllBranches(Integer id, Integer pageNo, Integer size);
    BranchDto getBranchDetails(Integer id);
    BranchDto updateBranch(BranchDto branchDto);
    BranchServiceListDto getAllServicesByBranchId(Integer id);
    String updateOwnBranchStatus(Integer id, String status);
}

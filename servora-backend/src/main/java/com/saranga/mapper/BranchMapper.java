package com.saranga.mapper;

import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.businessDtos.BusinessFullDetailsDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BranchMapper {
    @Autowired
    private ServiceMapper mapper;

    public Branch toBranch(BranchDto branchDto, Business business, List<BService> serviceList)
    {
        return new Branch(branchDto.name(), branchDto.address(), branchDto.phoneNumber() , business, serviceList);
    }

    public BranchDto toBranchDto(Branch branch) {
        return new BranchDto(branch.getId(), branch.getName(), branch.getAddress(), branch.getPhoneNumber(), branch.getBusiness().getId(), branch.getServiceList().stream().map(BService::getId).toList() );
    }
    public BranchServiceListDto toBranchServiceListDto(Branch branch, List<ServiceResponseDto> service)
    {
        return new BranchServiceListDto(branch.getId(), branch.getName(), service, service.size());
    }
}

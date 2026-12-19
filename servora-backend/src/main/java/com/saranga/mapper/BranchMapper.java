package com.saranga.mapper;

import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {
    @Autowired
    private ServiceMapper mapper;

    public Branch toBranch(BranchDto branchDto, Business business, BService service)
    {
        return new Branch(branchDto.name(), branchDto.address(), branchDto.phoneNumber() , business, service);
    }

    public BranchDto toBranchDto(Branch branch) {
        return new BranchDto(branch.getId(), branch.getName(), branch.getAddress(), branch.getPhoneNumber(), branch.getBusiness().getId(), mapper.toServiceResponseDto(branch.getService()));
    }
}

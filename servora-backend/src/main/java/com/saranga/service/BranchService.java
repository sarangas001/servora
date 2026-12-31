package com.saranga.service;

import com.saranga.Utils.BusinessUtils;
import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import com.saranga.exception.ApiException;
import com.saranga.exception.BusinessException;
import com.saranga.mapper.BranchMapper;
import com.saranga.mapper.ServiceMapper;
import com.saranga.repo.IBranchRepo;
import com.saranga.repo.IBusinessRepo;
import com.saranga.repo.IServiceRepo;
import com.saranga.service.impl.IBranchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BranchService implements IBranchService {
    private final IBranchRepo repo;
    private final IBusinessRepo businessRepo;
    private final IServiceRepo serviceRepo;
    private final BranchMapper mapper;
    private final ServiceMapper serviceMapper;
    private final BusinessUtils utils;

    public BranchService(IBranchRepo repo, IBusinessRepo businessRepo, IServiceRepo serviceRepo, BranchMapper mapper, ServiceMapper serviceMapper, BusinessUtils utils) {
        this.repo = repo;
        this.businessRepo = businessRepo;
        this.serviceRepo = serviceRepo;
        this.mapper = mapper;
        this.serviceMapper = serviceMapper;
        this.utils = utils;
    }


    @Override
    public BranchDto createBranch(BranchDto branchDto) {

        utils.findOwner(branchDto.businessId());

        Business business = businessRepo.findById(branchDto.businessId()).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + branchDto.businessId()));
        List<BService> serviceList = serviceRepo.findAllById(branchDto.serviceIds());

        Branch branch = mapper.toBranch(branchDto, business, serviceList);
        Branch savedBranch = repo.save(branch);

        return mapper.toBranchDto(savedBranch);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<BranchDto> getAllBranches(Integer id, Integer pageNo, Integer size) {

        if (!UserUtils.getUser().getUserRole().equals(UserRole.ADMIN))
        {
            utils.findOwner(id);
        }

        Business business = businessRepo.findById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));
        PageRequest pageable = PageRequest.of(pageNo, size, Sort.by("id"));
        Page<Branch> branchPage = repo.findByBusiness(business, pageable);
        List<BranchDto> list = branchPage.getContent()
                .stream()
                .map(mapper::toBranchDto).toList();
        return new PageResponseDto<BranchDto>(list, (int) branchPage.getTotalElements(), branchPage.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public BranchDto getBranchDetails(Integer id) {
        Branch branch = repo.findById(id).orElseThrow(() -> ApiException.notFound("Branch not found"));
        return mapper.toBranchDto(branch);
    }

    @Override
    @Transactional
    public BranchDto updateBranch(BranchDto branchDto) {
        if (!repo.existsByIdAndBusiness_User_Id(branchDto.id(), UserUtils.getUser().getId())) {
            throw ApiException.notFound("Branch not found");
        }

        List<BService> serviceList = serviceRepo.findAllById(branchDto.serviceIds());
        Branch branch = repo.findById(branchDto.id()).orElseThrow(() -> BusinessException.notFoundException("Branch not found"));

        branch.setName(branchDto.name());
        branch.setAddress(branchDto.address());
        branch.setPhoneNumber(branchDto.phoneNumber());
        branch.setServiceList(serviceList);

        return mapper.toBranchDto(repo.save(branch));
    }

    @Override
    @Transactional(readOnly = true)
    public BranchServiceListDto getAllServicesByBranchId(Integer id) {
        Branch branch = repo.findById(id).orElseThrow(() -> ApiException.notFound("Branch not found"));
        List<BService> serviceList = branch.getServiceList();
        List<ServiceResponseDto> list = serviceList.stream().map(serviceMapper::toServiceResponseDto).toList();
        return mapper.toBranchServiceListDto(branch, list);
    }

    @Override
    public String updateOwnBranchStatus(Integer id, String status) {
        if (!repo.existsByIdAndBusiness_User_Id(id, UserUtils.getUser().getId()))
            throw ApiException.notFound("Branch not found");
        repo.updateStatusById(id, status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        return "Successfully, Updated branch the status";
    }
}

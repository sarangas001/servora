package com.saranga.service;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchDto;
import com.saranga.entity.BService;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.mapper.BranchMapper;
import com.saranga.repo.IBranchRepo;
import com.saranga.repo.IBusinessRepo;
import com.saranga.repo.IServiceRepo;
import com.saranga.service.impl.IBranchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService implements IBranchService {
    private final IBranchRepo repo;
    private final IBusinessRepo businessRepo;
    private final IServiceRepo serviceRepo;
    private final BranchMapper mapper;

    public BranchService(IBranchRepo repo, IBusinessRepo businessRepo, IServiceRepo serviceRepo, BranchMapper mapper) {
        this.repo = repo;
        this.businessRepo = businessRepo;
        this.serviceRepo = serviceRepo;
        this.mapper = mapper;
    }


    @Override
    public BranchDto createBranch(BranchDto branchDto) {
        Business business = businessRepo.findById(branchDto.businessId()).get();
        BService service = serviceRepo.findById(branchDto.service().serviceCategory().getId()).get();
        Branch branch = mapper.toBranch(branchDto, business, service);
        Branch savedBranch = repo.save(branch);
        return mapper.toBranchDto(savedBranch);
    }

    @Override
    public PageResponseDto<BranchDto> getAllBranches(Integer id, Integer pageNo, Integer size) {
        Business business = businessRepo.findById(id).get();
        Sort sort = Sort.by(Sort.Direction.ASC, "name", "address", "phoneNumber", "business", "serviceResponseDto");
        PageRequest pageable = PageRequest.of(pageNo, size, sort);
        Page<Branch> branchPage = repo.findByBusiness(business, pageable);
        List<BranchDto> list = branchPage.getContent()
                .stream()
                .map(mapper::toBranchDto).toList();
        return new PageResponseDto<BranchDto>(list, (int) branchPage.getTotalElements(), branchPage.getTotalPages());
    }

    @Override
    public BranchDto getBranchDetails(Integer id) {
        Branch branch = repo.findById(id).get();
        return mapper.toBranchDto(branch);
    }

    @Override
    public BranchDto updateBranch(BranchDto branchDto) {
        Business business = businessRepo.findById(branchDto.businessId()).get();
        BService service = serviceRepo.findById(branchDto.service().serviceCategory().getId()).get();
        Branch saved = repo.save(mapper.toBranch(branchDto, business, service));
        return mapper.toBranchDto(saved);
    }
}

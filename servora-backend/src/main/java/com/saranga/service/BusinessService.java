package com.saranga.service;

import com.saranga.Utils.BusinessUtils;
import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.branchDto.FlatBranchServiceDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessFullDetailsDto;
import com.saranga.dto.businessDtos.OwnBusinessDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import com.saranga.exception.BusinessException;
import com.saranga.mapper.BusinessMapper;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.IBranchRepo;
import com.saranga.repo.IBusinessRepo;
import com.saranga.service.impl.IBusinessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BusinessService implements IBusinessService {

    private final IBusinessRepo repo;
    private final IBranchRepo branchRepo;
    private final BusinessUtils utils;

    private final BusinessMapper mapper;
    private final PageResponseMapper<BusinessDetailsDto> responseMapper;

    public BusinessService(IBusinessRepo repo, IBranchRepo branchRepo, BusinessUtils utils, BusinessMapper mapper, PageResponseMapper<BusinessDetailsDto> responseMapper) {
        this.repo = repo;
        this.branchRepo = branchRepo;
        this.utils = utils;
        this.mapper = mapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public PageResponseDto<BusinessDetailsDto> getActiveAllBusiness(Integer pageNo, Integer size) {
        PageRequest pageable = PageRequest.of(pageNo, size, Sort.by("id"));
        Page<BusinessDetailsDto> page = repo.findByStatus(Status.ACTIVE, pageable);
        return responseMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public BusinessFullDetailsDto getActiveFullDetailsBusiness(Integer id) {

        BusinessFullDetailsDto dto = repo.fetchActiveFullDetailsBusiness(id, Status.ACTIVE).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));

        List<Branch> list = branchRepo.findAllByBusiness_Id(id);

        List<BranchServiceListDto> list1 = list.stream().map(
                b -> new BranchServiceListDto(
                        b.getId(),
                        b.getName(),
                        b.getServiceList().stream().map(s -> new ServiceResponseDto(s.getId(), s.getName(), s.getDescription(), s.getPrice(), s.getDuration(), s.getStatus(), s.getServiceCategory().getId(), s.getServiceCategory().getName())).toList(),
                        b.getServiceList().size()
                )
        ).toList();

        dto.setBranchServiceList(list1);

        return dto;
    }

    @Override
    public List<OwnBusinessDto> getAllOwnBusinessDetails() {
        Integer userId = UserUtils.getUser().getId();
        return repo.findAllByUser_Id(userId);
    }

    @Override
    public BusinessFullDetailsDto getOwnBusinessDetails(Integer id) {

        utils.findOwner(id);

        BusinessFullDetailsDto dto = repo.fetchOwnFullDetailsBusiness(id, UserUtils.getUser().getId()).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));

        // Query 2: Fetch flat rows for branches + services + categories
        List<FlatBranchServiceDto> flatRows = branchRepo.findFlatServicesByBusiness(id);

        // Group flat rows by branchId while preserving query order
        Map<Integer, List<FlatBranchServiceDto>> groupByBranch = flatRows.stream()
                .collect(Collectors.groupingBy(FlatBranchServiceDto::branchId, LinkedHashMap::new, Collectors.toList() ));

        // Map each group into BranchServiceListDto
        List<BranchServiceListDto> list = groupByBranch.values().stream()
                .map(rows -> {
                    FlatBranchServiceDto first = rows.get(0);
                    List<ServiceResponseDto> services = rows.stream()
                            .filter(r -> r.serviceId() != null)
                            .map(r -> new ServiceResponseDto(
                                    r.serviceId(), r.serviceName(), r.description(), r.price(),
                                    r.duration(), r.status(), r.categoryId(), r.categoryName()
                            )).toList();
                    return new BranchServiceListDto(
                            first.branchId(), first.branchName(), services, services.size()
                    );
                }).toList();

        dto.setBranchServiceList(list);
        return dto;
    }

    @Override
    public BusinessDto addBusiness(BusinessDto businessDto) {
        User user = UserUtils.getUser();
        Business business = mapper.toBusiness(businessDto, Status.ACTIVE, LocalDateTime.now(), user);
        Business saved = repo.save(business);
        return mapper.toBusinessDto(saved);
    }

    @Override
    public String updateBusinessDetails(Integer id, BusinessDto businessDto) {
        utils.findOwner(id);
        repo.updateBusinessDto(id, businessDto);
        return "Successfully, updated ";
    }

    @Override
    public String changeTheStatusOfBusiness(Integer businessId, String status) {

        if (!UserUtils.getUser().getUserRole().equals(UserRole.ADMIN))
        {
            utils.findOwner(businessId);
        }

        repo.updateStatusById(businessId, status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        branchRepo.updateStatusByBusinessId(businessId, status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        return "Successfully, " + status + " Business and Branches";
    }



}

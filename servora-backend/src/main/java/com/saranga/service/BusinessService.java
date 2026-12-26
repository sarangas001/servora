package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.branchDto.FlatBranchServiceDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessFullDetailsDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.exception.BusinessException;
import com.saranga.mapper.BusinessMapper;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.IBranchRepo;
import com.saranga.repo.IBusinessRepo;
import com.saranga.repo.IServiceRepo;
import com.saranga.repo.IUserRepo;
import com.saranga.service.impl.IBusinessService;
import com.saranga.service.impl.IServiceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BusinessService implements IBusinessService {

    private final IBusinessRepo repo;
    private final IBranchRepo branchRepo;
    private final IServiceRepo serviceRepo;

    private final BusinessMapper mapper;
    private final PageResponseMapper<BusinessDetailsDto> responseMapper;

    public BusinessService(IBusinessRepo repo, IBranchRepo branchRepo, IServiceRepo serviceRepo, BusinessMapper mapper, PageResponseMapper<BusinessDetailsDto> responseMapper) {
        this.repo = repo;
        this.branchRepo = branchRepo;
        this.serviceRepo = serviceRepo;
        this.mapper = mapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public PageResponseDto<BusinessDetailsDto> getActiveAllBusiness(Integer pageNo, Integer size) {
        PageRequest pageable = PageRequest.of(pageNo, size);
        Page<BusinessDetailsDto> page = repo.findByStatus(Status.ACTIVE, pageable);
        return responseMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public BusinessFullDetailsDto getActiveFullDetailsBusiness(Integer id) {

        BusinessFullDetailsDto dto = repo.fetchActiveFullDetailsBusiness(id, Status.ACTIVE).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));

        List<Branch> list = branchRepo.findAllByBusiness(id);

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
    public List<BusinessDto> getAllOwnBusinessDetails() {
        Integer userId = UserUtils.getUser().getId();
        return repo.findAllByUser(userId);
    }

    @Override
    public BusinessFullDetailsDto getOwnBusinessDetails(Integer id) {
        BusinessFullDetailsDto dto = repo.fetchActiveFullDetailsBusiness(id, Status.ACTIVE).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));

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
    public BusinessDto updateBusinessDetails(Integer id, BusinessDto businessDto) {
        return repo.updateBusinessDto(id, businessDto).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));
    }

    @Override
    public String changeTheStatusOfBusiness(Integer businessId, String status) {
        repo.updateStatusById(businessId, status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        branchRepo.updateStatusByBusinessId(businessId, status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        return "Successfully, " + status + " Business and Branches";
    }

//    private final IBusinessRepo repo;
//    private final IServiceRepo serviceRepo;
//    private final BusinessMapper mapper;
//    private final PageResponseMapper<ServiceResponseDto> pageServiceMapper;
//    private final PageResponseMapper<BusinessDetailsDto> pageMapper;
//
//    public BusinessService(IBusinessRepo repo, BusinessMapper mapper, UserUtils userUtils, IServiceRepo serviceRepo, PageResponseMapper<ServiceResponseDto> pageServiceMapper, PageResponseMapper<BusinessDetailsDto> pageMapper) {
//        this.repo = repo;
//        this.mapper = mapper;
//        this.serviceRepo = serviceRepo;
//        this.pageServiceMapper = pageServiceMapper;
//        this.pageMapper = pageMapper;
//    }
//
//    @Override
//    public String addBusiness(BusinessDto businessDto) {
//        User user = UserUtils.getUser();
//
//        Business business = mapper.toBusiness(businessDto);
//
//        business.setUser(user);
//        business.setCreatedAt(LocalDateTime.now());
//        repo.save(business);
//        return "Successfully, Added the business";
//    }
//
//    @Override
//    public String changeTheStatusOfBusiness(Integer id, String status) {
//        Optional<Business> optional = repo.findById(id);
//        Business business = optional.get();
//        business.setStatus(status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
//        repo.save(business);
//        return "Successfully, " + status + " the " + business.getName() + " business";
//    }
//
//    @Override
//    public PageResponseDto<ServiceResponseDto> getServiceList(Integer id, String status, Integer pageNo, Integer size)
//    {
//        String []properties = {"name", "description", "price", "duration", "status", "serviceCategory"};
//        Sort sort = Sort.by(status.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, properties);
//        PageRequest pageable = PageRequest.of(pageNo, size, sort);
//        Page<ServiceResponseDto> page = serviceRepo.findByBusinessList_Id(id, pageable);
//        return pageServiceMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
//    }
//
//    @Override
//    public String addBusinessList(Integer id, List<Integer> services) {
//        Business business = repo.findById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));
//        List<BService> list = serviceRepo.findAllById(services);
//        for (BService s : list)
//        {
//            if (!s.getBusinessList().contains(business))
//            {
//                s.getBusinessList().add(business);
//            }
//        }
//        serviceRepo.saveAll(list);
//        return "Business added to " + list.size() + " Services";
//    }
//
//    @Override
//    public List<BusinessDto> getAllBusiness() {
//        List<Business> list = repo.findAll();
//        return list.stream().map(mapper::toBusinessDto).toList();
//    }
//
//
//
//    @Override
//    public PageResponseDto<BusinessDetailsDto> getActiveAllBusiness(Integer pageNo, Integer size) {
//
//        PageRequest pageable = PageRequest.of(pageNo, size);
//
//        Page<BusinessDetailsDto> page = repo.findByStatus(Status.ACTIVE, pageable);
//        List<BusinessDetailsDto> content = page.getContent();
//
//        page.getTotalPages();
//
//        return pageMapper.toPageResponse(content, (int) page.getTotalElements(), page.getTotalPages());
//    }
//
//    @Override
//    public BusinessDetailsDto getActiveBusinessDetails(Integer id) {
//        return repo.fetchByIdToBusinessDetailsDto(id, Status.ACTIVE).orElseThrow(() -> BusinessException.notFoundException("Business not found or not active " + id));
//    }
//
//    @Override
//    public BusinessAllDetailsDto getOwnBusinessDetails(Integer id) {
//        List<ServiceResponseDto> list = serviceRepo.fetchServiceResponseById(id);
//        BusinessAllDetailsDto business = repo.fetchOwnBusinessById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found or not active " + id));
//        business.setServiceResponseDto(list);
//        return business;
//    }
//
//    @Override
//    public List<BusinessAllDetailsDto> getAllOwnBusinessDetails() {
//        Integer id = UserUtils.getUser().getId();
//        return repo.fetchOwnAllBusinessByUserId(id);
//    }
//
//    @Override
//    @Transactional
//    public BusinessAllDetailsDto updateBusinessDetails(Integer id, BusinessAllDetailsDto businessDto) {
//
//        //Get business
//        Business business = repo.findById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found"));
//        if (business.getUser() == null
//                || !business.getUser().getId().equals(UserUtils.getUser().getId())) {
//            throw BusinessException.notFoundException("Business not found");
//        }
//
//        // 1. Update Business fields
//        repo.updateBusinessDetails(id, businessDto);
//
//        // 2. Extract unique service IDs
//        Set<Integer> newList = businessDto.getServiceResponseDto() == null
//                ? Collections.emptySet()
//                : businessDto.getServiceResponseDto().stream()
//                .map(ServiceResponseDto::id).filter(Objects::nonNull)
//                .collect(Collectors.toSet());
//
//        // 3. Remove deselected services (passes dummy list [-1] when empty to avoid SQL syntax error on IN ())
//        boolean hasIds = !newList.isEmpty();
//        serviceRepo.deleteRemovedServices(id, hasIds ? newList : List.of(-1), hasIds );
//
//        // 4. Add newly selected services without duplicates
//        if (hasIds) {
//            serviceRepo.addNewServices(id, newList);
//        }
//
//        List<ServiceResponseDto> list = serviceRepo.fetchServiceResponseById(id);
//        BusinessAllDetailsDto business1 = repo.fetchOwnBusinessById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found or not active " + id));
//        business1.setServiceResponseDto(list);
//        return business1;
//
//    }

}

package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.exception.BusinessException;
import com.saranga.mapper.BusinessMapper;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.IBusinessRepo;
import com.saranga.repo.IServiceRepo;
import com.saranga.service.impl.IBusinessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BusinessService implements IBusinessService {
    private final IBusinessRepo repo;
    private final IServiceRepo serviceRepo;
    private final BusinessMapper mapper;
    private final PageResponseMapper<ServiceResponseDto> pageServiceMapper;
    private final PageResponseMapper<BusinessSummaryDto> pageMapper;

    public BusinessService(IBusinessRepo repo, BusinessMapper mapper, UserUtils userUtils, IServiceRepo serviceRepo, PageResponseMapper<ServiceResponseDto> pageServiceMapper, PageResponseMapper<BusinessSummaryDto> pageMapper) {
        this.repo = repo;
        this.mapper = mapper;
        this.serviceRepo = serviceRepo;
        this.pageServiceMapper = pageServiceMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public String addBusiness(BusinessDto businessDto) {

        User user = UserUtils.getUser();

        Business business = mapper.toBusiness(businessDto);

        business.setUser(user);
        business.setCreatedAt(LocalDateTime.now());
        repo.save(business);
        return "Successfully, Added the business";
    }

    @Override
    public PageResponseDto<BusinessSummaryDto> getMyAllBusiness(String status, Integer pageNo, Integer size) {

        User user = UserUtils.getUser();

        Sort sort = Sort.by(status.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, "id", "name", "description", "status", "address", "createdAt");
        PageRequest pageable = PageRequest.of(pageNo, size, sort);

        Page<BusinessSummaryDto> page = repo.findByUser(user, pageable);
        List<BusinessSummaryDto> content = page.getContent();

        page.getTotalPages();

        return pageMapper.toPageResponse(content, (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public BusinessDto getBusinessDetails(Integer id) {
        Business business = repo.findById(id).orElseThrow(() -> BusinessException.notFoundException("Business not found : " + id));
        return mapper.toBusinessDto(business);
    }

    @Override
    public BusinessDto updateBusinessDetails(Integer id, BusinessDto businessDto) {
        Optional<Business> optional = repo.findById(id);
        Business business = optional.get();
        Business mapperBusiness = mapper.toBusiness(business, businessDto);
        Business saved = repo.save(mapperBusiness);
        return mapper.toBusinessDto(saved);
    }

    @Override
    public String changeTheStatusOfBusiness(Integer id, String status) {
        Optional<Business> optional = repo.findById(id);
        Business business = optional.get();
        business.setStatus(status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        repo.save(business);
        return "Successfully, " + status + " the " + business.getName() + " business";
    }

    @Override
    public PageResponseDto<ServiceResponseDto> getServiceList(Integer id, String status, Integer pageNo, Integer size)
    {
        String []properties = {"name", "description", "price", "duration", "status", "serviceCategory"};
        Sort sort = Sort.by(status.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, properties);
        PageRequest pageable = PageRequest.of(pageNo, size, sort);
        Page<ServiceResponseDto> page = serviceRepo.findByBusinessList_Id(id, pageable);
        return pageServiceMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public String addBusinessList(Integer id, List<Integer> services) {
        Business business = repo.findById(id).get();
        List<BService> list = serviceRepo.findAllById(services);
        for (BService s : list)
        {
            if (!s.getBusinessList().contains(business))
            {
                s.getBusinessList().add(business);
            }
        }
        serviceRepo.saveAll(list);
        return "Business added to " + list.size() + " Services";
    }

    @Override
    public List<BusinessDto> getAllBusiness() {
        List<Business> list = repo.findAll();
        return list.stream().map(mapper::toBusinessDto).toList();
    }
}

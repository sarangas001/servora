package com.saranga.service;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.entity.ServiceCategory;
import com.saranga.enums.Status;
import com.saranga.exception.ApiException;
import com.saranga.exception.ServiceException;
import com.saranga.mapper.ServiceMapper;
import com.saranga.repo.IServiceCategoryRepo;
import com.saranga.repo.IServiceRepo;
import com.saranga.service.impl.IServiceService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class ServiceService implements IServiceService {
    private final IServiceRepo repo;
    private final IServiceCategoryRepo serviceCategoryRepo;

    private final ServiceMapper mapper;

    public ServiceService(IServiceRepo repo, IServiceCategoryRepo serviceCategoryRepo, ServiceMapper mapper) {
        this.repo = repo;
        this.serviceCategoryRepo = serviceCategoryRepo;
        this.mapper = mapper;
    }


    @Override
    public ServiceResponseDto createService(ServiceDto serviceDto) {
        ServiceCategory serviceCategory = findCategory(serviceDto.serviceCategoryId());
        BService service = mapper.toService(serviceDto,serviceCategory);
        BService bService = repo.save(service);

        return mapper.toServiceResponseDto(bService);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResponseDto getActiveService(Integer id) {
        BService service = repo.findByIdAndStatus(id, Status.ACTIVE).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "Services is not active"));
        return mapper.toServiceResponseDto(service);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResponseDto getService(Integer id) {
        return mapper.toServiceResponseDto(findService(id));
    }

    @Override
    @Transactional
    public ServiceResponseDto updateStatus(Integer id, String status) {
        BService bService = findService(id);
        bService.setStatus(status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);

        return mapper.toServiceResponseDto(repo.save(bService));
    }

    @Override
    public List<ServiceResponseDto> getAllService() {

        return repo.findAll().stream().map(mapper::toServiceResponseDto).toList();
    }

    @Override
    @Transactional
    public ServiceResponseDto updateService(Integer id, ServiceDto serviceDto) {
        BService bService = findService(id);

        ServiceCategory serviceCategory = findCategory(serviceDto.serviceCategoryId());

        BService service = mapper.toService(bService, serviceDto, serviceCategory);
        return mapper.toServiceResponseDto(repo.save(service));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponseDto> getAllActiveService() {
        return repo.findAllByStatus(Status.ACTIVE).stream().map(mapper::toServiceResponseDto).toList();
    }

    private BService findService(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Service not found"));
    }

    private ServiceCategory findCategory(Integer id) {
        return serviceCategoryRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found"));
    }

}

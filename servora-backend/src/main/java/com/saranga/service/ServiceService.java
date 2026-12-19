package com.saranga.service;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.entity.BService;
import com.saranga.entity.ServiceCategory;
import com.saranga.enums.Status;
import com.saranga.mapper.ServiceMapper;
import com.saranga.repo.IServiceCategoryRepo;
import com.saranga.repo.IServiceRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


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
    public BService createService(ServiceDto serviceDto) {
        Optional<ServiceCategory> optional = serviceCategoryRepo.findById(serviceDto.serviceCategoryId());
        ServiceCategory serviceCategory = optional.get();
        BService service = mapper.toService(serviceDto,serviceCategory);
        return repo.save(service);
    }

    @Override
    public BService getService(Integer id) {
        Optional<BService> optional = repo.findById(id);
        return optional.get();
    }

    @Override
    public BService updateStatus(Integer id, String status) {
        BService bService = repo.findById(id).get();
        bService.setStatus(status.equalsIgnoreCase("active") ? Status.ACTIVE : Status.INACTIVE);
        return repo.save(bService);
    }

    @Override
    public List<BService> getAllService() {
        return repo.findAll();
    }

    @Override
    public BService updateService(Integer id, ServiceDto serviceDto) {
        BService bService = repo.findById(id).get();

        Optional<ServiceCategory> optional = serviceCategoryRepo.findById(serviceDto.serviceCategoryId());
        ServiceCategory serviceCategory = optional.get();

        BService service = mapper.toService(bService, serviceDto, serviceCategory);

        return repo.save(service);
    }
}

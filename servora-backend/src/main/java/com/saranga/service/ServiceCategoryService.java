package com.saranga.service;

import com.saranga.entity.ServiceCategory;
import com.saranga.repo.IServiceCategoryRepo;
import com.saranga.service.impl.IServiceCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ServiceCategoryService implements IServiceCategoryService {
    private final IServiceCategoryRepo repo;

    public ServiceCategoryService(IServiceCategoryRepo repo) {
        this.repo = repo;
    }

    @Override
    public String addCategory(ServiceCategory serviceCategory) {
        serviceCategory.setId(null);
        ServiceCategory save = repo.save(serviceCategory);
        return "Successfully, added the "+ serviceCategory.getName();
    }

    @Override
    public ServiceCategory getCategory(Integer id) {
        Optional<ServiceCategory> optional = repo.findById(id);
        return optional.get();
    }

    @Override
    public List<ServiceCategory> getAllCategory() {
        return repo.findAll();
    }

    @Override
    public ServiceCategory updateCategory(ServiceCategory serviceCategory) {
        return repo.save(serviceCategory);
    }

    @Override
    public String deleteCategory(Integer id) {

        Optional<ServiceCategory> optional = repo.findById(id);

        ServiceCategory serviceCategory = optional.get();

        repo.deleteById(id);

        return "Successfully, deleted the " + serviceCategory.getName() ;
    }
}

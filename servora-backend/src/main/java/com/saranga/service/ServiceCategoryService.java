package com.saranga.service;

import com.saranga.entity.ServiceCategory;
import com.saranga.exception.ApiException;
import com.saranga.repo.IServiceCategoryRepo;
import com.saranga.service.impl.IServiceCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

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
        return repo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found"));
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
        ServiceCategory serviceCategory= repo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found"));

        repo.deleteById(id);

        return "Successfully, deleted the " + serviceCategory.getName() ;
    }
}

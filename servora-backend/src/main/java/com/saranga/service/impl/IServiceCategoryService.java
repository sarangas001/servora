package com.saranga.service.impl;

import com.saranga.entity.ServiceCategory;

import java.util.List;

public interface IServiceCategoryService {
    String addCategory(ServiceCategory serviceCategory);
    ServiceCategory getCategory(Integer id);
    List<ServiceCategory> getAllCategory();
    ServiceCategory updateCategory(ServiceCategory serviceCategory);
    String deleteCategory(Integer id);
}

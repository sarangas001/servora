package com.saranga.repo;

import com.saranga.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IServiceCategoryRepo extends JpaRepository<ServiceCategory, Integer> {
}

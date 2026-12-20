package com.saranga.repo;

import com.saranga.entity.Branch;
import com.saranga.entity.Business;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IBranchRepo extends JpaRepository<Branch, Integer> {
    Page<Branch> findByBusiness(Business business, Pageable pageable);
}

package com.saranga.repo;

import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IBusinessRepo extends JpaRepository<Business, Integer> {
    Page<BusinessSummaryDto> findByUser(User user, Pageable pageable);
}

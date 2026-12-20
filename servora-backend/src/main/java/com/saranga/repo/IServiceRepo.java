package com.saranga.repo;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface IServiceRepo extends JpaRepository<BService, Integer> {

    Page<ServiceResponseDto> findByBusinessList_Id(Integer id, Pageable pageable);
}

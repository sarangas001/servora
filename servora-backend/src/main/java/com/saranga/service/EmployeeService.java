package com.saranga.service;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.dto.employeeDto.EmployeeFullDetailsDto;
import com.saranga.dto.employeeDto.EmployeeResponseDto;
import com.saranga.entity.Employee;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.IEmployeeRepo;
import com.saranga.service.impl.IEmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService implements IEmployeeService {

    private final IEmployeeRepo repo;
    private final PageResponseMapper<EmployeeResponseDto> responseMapper;

    public EmployeeService(IEmployeeRepo repo, PageResponseMapper<EmployeeResponseDto> responseMapper) {
        this.repo = repo;
        this.responseMapper = responseMapper;
    }

    @Override
    @Transactional
    public EmployeeDto addEmployeeToBranch(EmployeeDto dto) {
        Optional<Employee> existingOpt = repo.findByUserIdWithBranches(dto.userId());
        return null;
    }

    @Override
    public List<EmployeeFullDetailsDto> getBranchAndBusinessDetails(Integer id) {
        return repo.fetchAllById(id);
    }

    @Override
    public PageResponseDto<EmployeeResponseDto> getAllEmployees(Integer branchId, Integer pageNo, Integer pgSize) {
        PageRequest pageable = PageRequest.of(pageNo, pgSize);
        Page<EmployeeResponseDto> page = repo.fetchAllByBranchId(branchId, pageable);
        return responseMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }
}

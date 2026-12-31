package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.dto.employeeDto.EmployeeFullDetailsDto;
import com.saranga.dto.employeeDto.EmployeeResponseDto;
import com.saranga.entity.Branch;
import com.saranga.entity.Employee;
import com.saranga.entity.User;
import com.saranga.exception.ApiException;
import com.saranga.exception.UserException;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.repo.IBranchRepo;
import com.saranga.repo.IEmployeeRepo;
import com.saranga.repo.IUserRepo;
import com.saranga.service.impl.IEmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService implements IEmployeeService {

    private final IEmployeeRepo repo;
    private final IBranchRepo branchRepo;
    private final PageResponseMapper<EmployeeResponseDto> responseMapper;
    private final IUserRepo userRepo;

    public EmployeeService(IEmployeeRepo repo, IBranchRepo branchRepo, PageResponseMapper<EmployeeResponseDto> responseMapper, IUserRepo userRepo) {
        this.repo = repo;
        this.branchRepo = branchRepo;
        this.responseMapper = responseMapper;
        this.userRepo = userRepo;
    }

    @Override
    @Transactional
    public EmployeeDto addEmployeeToBranch(EmployeeDto dto) {

        Branch branch = branchRepo.findById(dto.branchId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Branch not found : " + dto.branchId()));

        Integer ownerId = branch.getBusiness().getUser().getId();

        if (!ownerId.equals(UserUtils.getUser().getId()))
        {
            throw new ApiException(HttpStatus.NOT_FOUND, "Branch not found : " + dto.branchId());
        }

        // Already an employee
        Employee employee = repo.findByUserIdWithBranches(dto.userId()).orElseGet(() -> {
            User user = userRepo.findById(dto.userId())
                    .orElseThrow(() -> UserException.userNotFound("User not found : " + dto.userId()));
            return new Employee(null, dto.status(), user, new ArrayList<>());
        });

        // Add the branch only if it is not in the list
        boolean alreadyInBranch = employee.getBranchList().stream()
                .anyMatch(b -> b.getId().equals(branch.getId()));

        if (!alreadyInBranch)
        {
            employee.getBranchList().add(branch);
        }

        Employee saved = repo.save(employee);

        return new EmployeeDto(saved.getId(), dto.userId(), saved.getStatus(), branch.getId() );
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeFullDetailsDto> getBranchAndBusinessDetails(Integer id) {
        Integer userId = UserUtils.getUser().getId();

        // Employee reading their own record
        if (repo.existsByIdAndUser_Id(id, userId))
            return repo.fetchAllById(id);

        // Business owner: only sees this employee's work in their own branches
        List<EmployeeFullDetailsDto> details = repo.fetchAllByIdAndOwnerId(id, userId);

        if (details.isEmpty())
            throw ApiException.notFound("Employee not found : " + id);

        return details;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<EmployeeResponseDto> getAllEmployees(Integer branchId, Integer pageNo, Integer size) {

        if (!branchRepo.existsByIdAndBusiness_User_Id(branchId, UserUtils.getUser().getId()))
            throw ApiException.notFound("Branch not found : " + branchId);

        PageRequest pageable = PageRequest.of(pageNo, size, Sort.by("id"));
        Page<EmployeeResponseDto> page = repo.fetchAllByBranchId(branchId, pageable);
        return responseMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }
}

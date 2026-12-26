package com.saranga.service;

import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.entity.Employee;
import com.saranga.repo.IEmployeeRepo;
import com.saranga.service.impl.IEmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService implements IEmployeeService {

    private final IEmployeeRepo repo;

    public EmployeeService(IEmployeeRepo repo) {
        this.repo = repo;
    }

    @Override
    @Transactional
    public EmployeeDto addEmployeeToBranch(EmployeeDto dto) {
        Optional<Employee> existingOpt = repo.findByUserIdWithBranches(dto.userId());
        return null;
    }
}

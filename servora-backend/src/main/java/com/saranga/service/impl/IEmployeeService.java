package com.saranga.service.impl;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.dto.employeeDto.EmployeeFullDetailsDto;
import com.saranga.dto.employeeDto.EmployeeResponseDto;
import jakarta.validation.Valid;

import java.util.List;

public interface IEmployeeService {
    EmployeeDto addEmployeeToBranch(@Valid EmployeeDto employeeDto);
    List<EmployeeFullDetailsDto> getBranchAndBusinessDetails(Integer id);
    PageResponseDto<EmployeeResponseDto> getAllEmployees(Integer branchId, Integer pageNo, Integer pgSize);
}

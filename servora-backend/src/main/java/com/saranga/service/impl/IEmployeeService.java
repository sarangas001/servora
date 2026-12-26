package com.saranga.service.impl;

import com.saranga.dto.employeeDto.EmployeeDto;
import jakarta.validation.Valid;

public interface IEmployeeService {
    EmployeeDto addEmployeeToBranch(@Valid EmployeeDto employeeDto);
}

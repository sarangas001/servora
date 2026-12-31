package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.employeeDto.EmployeeDto;
import com.saranga.dto.employeeDto.EmployeeFullDetailsDto;
import com.saranga.dto.employeeDto.EmployeeResponseDto;
import com.saranga.service.impl.IEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController
{

    private final IEmployeeService service;

    public EmployeeController(IEmployeeService service) {
        this.service = service;
    }

    // CREATE
    // <--------------> BUSINESS <-------------->
    @PostMapping("/add")
    @Operation(summary = "Added the Branch", description = "After searching the users by their name , then added to the branch")
    public ResponseEntity<EmployeeDto> addEmployeeToBusiness(@Valid @RequestBody EmployeeDto employeeDto)
    {
        return new ResponseEntity<>(service.addEmployeeToBranch(employeeDto), HttpStatus.CREATED);
    }

    // READ
    // <--------------> BUSINESS <-------------->
    @GetMapping("/get/{branchId}")
    @Operation(summary = "Get the Branch employees", description = "After adding , then Get all the employees from branch")
    public ResponseEntity<PageResponseDto<EmployeeResponseDto>> getEmployeeToBusiness(@PathVariable("branchId")Integer branchId, @RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize")Integer pageSize)
    {
        return new ResponseEntity<>(service.getAllEmployees(branchId, pageNo, pageSize), HttpStatus.OK);
    }

    // <-------------> Employee <--------------->
    @GetMapping("/employee/get/{id}")
    @Operation(summary = "Get the what branch and business are working", description = "Get the what business are working")
    public ResponseEntity<List<EmployeeFullDetailsDto>> getBranchAndBusiness(@PathVariable("id")Integer id)
    {
        return new ResponseEntity<>(service.getBranchAndBusinessDetails(id), HttpStatus.OK);
    }

    // UPDATE

    // DELETE

}

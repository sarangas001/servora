package com.saranga.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController
{
    @PostMapping("/add")
    @Operation(summary = "Added to the business", description = "1 - Employee need to create the normal user, then search the employee and added to the business")
    public ResponseEntity<String> addEmployeeToBusiness()
    {
        return new ResponseEntity<>("Added", HttpStatus.CREATED);
    }

    @PostMapping("/get/{businessId}")
    @Operation(summary = "Get to the business", description = "Business get their all employees")
    public ResponseEntity<String> getEmployeeByBusiness()
    {
        return new ResponseEntity<>("Get", HttpStatus.CREATED);
    }

}

package com.saranga.controller;

import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.service.impl.IBranchService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/branch")
public class BranchController {

    private final IBranchService service;

    public BranchController(IBranchService service) {
        this.service = service;
    }

    // <-------------> ANY SIGNED-IN USER <----------------->

    @GetMapping("/{id}")
    @Operation(summary = "Get branch details", description = "Any signed-in user can get the details of a branch")
    public ResponseEntity<BranchDto> getBranchDetails(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getBranchDetails(id), HttpStatus.OK);
    }

    // <-------------> PUBLIC <----------------->
    @GetMapping("/{id}/services")
    @Operation(summary = "Get services by branch", description = "Anyone can get the services of a branch")
    public ResponseEntity<BranchServiceListDto> getAllServicesAgainstBranch(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getAllServicesByBranchId(id), HttpStatus.OK);
    }

}

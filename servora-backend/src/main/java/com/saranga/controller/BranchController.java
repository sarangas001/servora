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

    // <-------------> ADMIN <----------------->

    @GetMapping("/{id}")
    @Operation(summary = "Only Admin can get All the branches", description = "Only Admin can get All the branches")
    public ResponseEntity<BranchDto> getBranchDetails(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getBranchDetails(id), HttpStatus.OK);
    }

    @GetMapping("/{id}/services")
    @Operation(summary = "Only Admin can get Services by Branch", description = "Only Admin can get Services by Branch")
    public ResponseEntity<BranchServiceListDto> getAllServicesAgainstBranch(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getAllServicesByBranchId(id), HttpStatus.OK);
    }

}

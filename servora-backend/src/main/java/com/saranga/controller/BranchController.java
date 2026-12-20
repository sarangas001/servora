package com.saranga.controller;

import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.service.impl.IBranchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/branch")
public class BranchController {
    @Autowired
    private IBranchService service;

    @GetMapping("/{id}")
    public ResponseEntity<BranchDto> getAllBranches(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getBranchDetails(id), HttpStatus.OK);
    }

    @GetMapping("/{id}/services")
    public ResponseEntity<BranchServiceListDto> getAllServicesAgainstBranch(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getAllServicesByBranchId(id), HttpStatus.OK);
    }

}

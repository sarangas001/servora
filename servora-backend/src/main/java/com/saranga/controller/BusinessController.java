package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.businessDtos.BusinessAllDetailsDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.service.impl.IBranchService;
import com.saranga.service.impl.IBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business")
public class BusinessController {
    private final IBusinessService service;
    private final IBranchService branchService;

    public BusinessController(IBusinessService service, IBranchService branchService) {
        this.service = service;
        this.branchService = branchService;
    }
    // <------------> EVERYONE <--------->
    @GetMapping("/all")
    @Operation(summary = "anyone can get all business Summery", description = "anyone can get all business Summery")
    public ResponseEntity<PageResponseDto<BusinessSummaryDto>> getActiveAllBusiness(@RequestParam("pageNo") Integer pageNo, @RequestParam Integer size)
    {
        return new ResponseEntity<>(service.getActiveAllBusiness(pageNo, size) , HttpStatus.OK);
    }

    @GetMapping("/me/{id}")
    @Operation(summary = "anyone can get a business Details", description = "anyone can get a business Details")
    public ResponseEntity<BusinessDetailsDto> getActiveBusiness(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<BusinessDetailsDto>(service.getActiveBusinessDetails(id) , HttpStatus.OK);
    }

    @GetMapping("/{id}/services")
    @Operation(summary = "anyone can get a business Services Details", description = "anyone can get a business Servoices Details")
    public ResponseEntity<PageResponseDto<ServiceResponseDto>> getServices(@PathVariable("id") Integer id, @RequestParam("status") String status, @RequestParam("pageNo") Integer pageNo, @RequestParam("size") Integer size)
    {
        return new ResponseEntity<>(service.getServiceList(id,status,pageNo,size) , HttpStatus.OK);
    }

    // <------------> BUSINESS <--------->
    @PostMapping("/own/add")
    @Operation(summary = "Only Businessman add business", description = "Only Businessman add business")
    public ResponseEntity<String> addBusiness(@RequestBody BusinessDto businessDto)
    {
        return new ResponseEntity<>(service.addBusiness(businessDto) , HttpStatus.CREATED);
    }

    @GetMapping("/own/all")
    @Operation(summary = "Only Businessman can get own all business", description = "frontend can see own all business")
    public ResponseEntity<List<BusinessSummaryDto>> getAllOwnBusiness()
    {
        return new ResponseEntity<>(service.getAllOwnBusinessDetails() , HttpStatus.OK);
    }

    @GetMapping("/own/{id}")
    @Operation(summary = "Only Businessman can get own business details", description = "frontend can see own business details")
    public ResponseEntity<BusinessAllDetailsDto> getOwnBusinessDetails(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getOwnBusinessDetails(id) , HttpStatus.OK);
    }

    @PutMapping("/own/{id}")
    @Operation(summary = "Only Businessman can update own business details", description = "frontend can see own business details, then Businessman can update own business details")
    public ResponseEntity<BusinessAllDetailsDto> updateBusinessDetails(@PathVariable("id") Integer id, @RequestBody BusinessAllDetailsDto businessDto)
    {
        return new ResponseEntity<>(service.updateBusinessDetails(id,businessDto) , HttpStatus.OK);
    }

    @PostMapping("/{id}/services")
    @Operation(summary = "Only Businessman can added services", description = "Only Businessman can added services")
    public ResponseEntity<String> addService(@PathVariable("id") Integer id,@RequestBody List<Integer> services)
    {
        return new ResponseEntity<>(service.addBusinessList(id, services) , HttpStatus.OK);
    }

    // Branches
    @PostMapping("/branch")
    @Operation(summary = "Only Businessman can create branch and added to  business", description = "Only Businessman can create branch and added to  business")
    public ResponseEntity<BranchDto> createBranch(@RequestBody BranchDto branchDto)
    {
        return new ResponseEntity<>(branchService.createBranch(branchDto), HttpStatus.CREATED);
    }
    @PutMapping("/update/branch")
    @Operation(summary = "Only Businessman can update branch", description = "Only Businessman can update branch")
    public ResponseEntity<BranchDto> updateBranch(@RequestBody BranchDto branchDto)
    {
        return new ResponseEntity<>(branchService.updateBranch(branchDto), HttpStatus.CREATED);
    }

    // <----------------> BUSINESS & ADMIN <--------------------->

    @GetMapping("/{id}/branch")
    @Operation(summary = "Only Businessman and admin can get All the branches", description = "Only Businessman can get All the branches")
    public ResponseEntity<PageResponseDto<BranchDto>> getAllBranch(@PathVariable("id") Integer id, @RequestParam("pageNo")Integer pageNo, @RequestParam("size") Integer size)
    {
        return new ResponseEntity<>(branchService.getAllBranches(id, pageNo, size), HttpStatus.OK);
    }

    @PatchMapping("/{id}/{status}")
    @Operation(summary = "Only Businessman and can update Status business", description = "Only Businessman and can update Status business")
    public ResponseEntity<String> changeTheStatusOfBusiness(@PathVariable("id") Integer businessId, @PathVariable("status") String status)
    {
        return new ResponseEntity<>(service.changeTheStatusOfBusiness(businessId, status) , HttpStatus.OK);
    }

}

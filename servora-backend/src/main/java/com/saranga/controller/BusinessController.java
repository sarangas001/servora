package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.branchDto.BranchDto;
import com.saranga.dto.businessDtos.*;
import com.saranga.service.impl.IBranchService;
import com.saranga.service.impl.IBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @Operation(summary = "anyone can get all business details", description = "frontend can see the all the business details")
    public ResponseEntity<PageResponseDto<BusinessDetailsDto>> getActiveAllBusiness(@RequestParam(name = "pageNo", defaultValue = "0") @Min(0) Integer pageNo, @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(50) Integer size)
    {
        return new ResponseEntity<>(service.getActiveAllBusiness(pageNo, size) , HttpStatus.OK);
    }

    // Everyone want to see active the Business -> branches -> services -> service category
    @GetMapping("/get/{id}")
    @Operation(summary = "anyone can get a full business details", description = "Everyone want to see active the Business -> branches -> services -> service category")
    public ResponseEntity<BusinessFullDetailsDto> getActiveFullBusiness(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getActiveFullDetailsBusiness(id), HttpStatus.OK);
    }

    // <------------> BUSINESS <--------->
    // Step - 1
    @PostMapping("/own/add")
    @Operation(summary = "Only Businessman add business", description = "Step 1 -> Added the basic business")
    public ResponseEntity<BusinessDto> addBusiness(@Valid @RequestBody BusinessDto businessDto)
    {
        return new ResponseEntity<>(service.addBusiness(businessDto) , HttpStatus.CREATED);
    }

    // Step - 2
    @PostMapping("/own/add/branch")
    @Operation(summary = "Only Businessman can create branch with Services and added to  business", description = "Step 2 -> Added the branch to the business while creating the branch")
    public ResponseEntity<BranchDto> createBranch(@Valid @RequestBody BranchDto branchDto)
    {
        return new ResponseEntity<>(branchService.createBranch(branchDto), HttpStatus.CREATED);
    }

    @GetMapping("/own/all")
    @Operation(summary = "Only Businessman can get own all business", description = "frontend can see own all business")
    public ResponseEntity<List<OwnBusinessDto>> getAllOwnBusiness()
    {
        return new ResponseEntity<>(service.getAllOwnBusinessDetails() , HttpStatus.OK);
    }

    @GetMapping("/own/{id}")
    @Operation(summary = "Only Businessman can get own business details", description = "frontend can see own business details")
    public ResponseEntity<BusinessFullDetailsDto> getOwnBusinessDetails(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getOwnBusinessDetails(id) , HttpStatus.OK);
    }

    // Update have 2 steps - 1
    @PutMapping("/own/{id}")
    @Operation(summary = "Only Businessman can update own business details", description = " Step - 1, frontend can see own business details, then Businessman can update own only business business details,")
    public ResponseEntity<String> updateBusinessDetails(@PathVariable("id") Integer id, @Valid @RequestBody BusinessDto businessDto)
    {
        return new ResponseEntity<>(service.updateBusinessDetails(id,businessDto) , HttpStatus.CREATED);
    }

    // Update have 2 steps - 1
    @PutMapping("/update/branch")
    @Operation(summary = "Only Businessman can update branch", description = "Only Businessman can update branch")
    public ResponseEntity<BranchDto> updateBranch(@RequestBody BranchDto branchDto)
    {
        return new ResponseEntity<>(branchService.updateBranch(branchDto), HttpStatus.CREATED);
    }

    @PatchMapping("/update/branch/{id}")
    @Operation(summary = "Only Businessman can update the status of his branch", description = "Only Businessman can update the status of his branch")
    public ResponseEntity<String> updateBranch(@PathVariable("id") Integer id, @RequestParam("status") String status)
    {
        return new ResponseEntity<>(branchService.updateOwnBranchStatus(id, status), HttpStatus.CREATED);
    }

    // <----------------> BUSINESS & ADMIN <--------------------->

    @GetMapping("/{id}/branch")
    @Operation(summary = "Only Businessman and admin can get All the branches", description = "Only Businessman can get All the branches")
    public ResponseEntity<PageResponseDto<BranchDto>> getAllBranch(
            @PathVariable("id") Integer id,
            @RequestParam(name = "pageNo", defaultValue = "0") @Min(0) Integer pageNo,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(50) Integer size)
    {
        return new ResponseEntity<>(branchService.getAllBranches(id, pageNo, size), HttpStatus.OK);
    }

    @PatchMapping("/{id}/{status}")
    @Operation(summary = "Only Businessman and admin can update Status business", description = "Only Businessman and admin can update Status business")
    public ResponseEntity<String> changeTheStatusOfBusiness(@PathVariable("id") Integer businessId, @PathVariable("status") String status)
    {
        return new ResponseEntity<>(service.changeTheStatusOfBusiness(businessId, status) , HttpStatus.OK);
    }

}

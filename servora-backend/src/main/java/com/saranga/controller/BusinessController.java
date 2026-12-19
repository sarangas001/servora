package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.service.IBusinessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business")
public class BusinessController {
    private final IBusinessService service;

    public BusinessController(IBusinessService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addBusiness(@RequestBody BusinessDto businessDto)
    {
        return new ResponseEntity<>(service.addBusiness(businessDto) , HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<PageResponseDto<BusinessSummaryDto>> getMyAllBusiness(@RequestParam("status") String status, @RequestParam("pageNo") Integer pageNo, @RequestParam Integer size)
    {
        return new ResponseEntity<>(service.getMyAllBusiness(status, pageNo, size) , HttpStatus.OK);
    }

}

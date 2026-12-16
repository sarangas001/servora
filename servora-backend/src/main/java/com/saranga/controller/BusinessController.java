package com.saranga.controller;

import com.saranga.dto.usersDto.BusinessDto;
import com.saranga.service.IBusinessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}

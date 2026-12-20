package com.saranga.controller;

import com.saranga.dto.businessDtos.BusinessDto;
import com.saranga.service.impl.IBusinessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final IBusinessService businessService;

    public PublicController(IBusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping("/all-business")
    public ResponseEntity<List<BusinessDto>> getAllBusiness()
    {
        return new ResponseEntity<>(businessService.getAllBusiness(), HttpStatus.OK);
    }

}

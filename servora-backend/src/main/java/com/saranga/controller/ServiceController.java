package com.saranga.controller;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.BService;
import com.saranga.service.IServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service")
public class ServiceController {
    @Autowired
    private IServiceService service;

    @PostMapping("/add")
    public ResponseEntity<ServiceResponseDto> createService(@RequestBody ServiceDto serviceDto)
    {
        return new ResponseEntity<>(service.createService(serviceDto),HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponseDto> getService(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getService(id),HttpStatus.OK);
    }

    @PatchMapping("/{id}/{status}")
    public ResponseEntity<ServiceResponseDto> updateService(@PathVariable("id") Integer id, @PathVariable("status") String status)
    {
        return new ResponseEntity<>(service.updateStatus(id,status),HttpStatus.OK);
    }

    @GetMapping("/get-all")
    public ResponseEntity<List<ServiceResponseDto>> getAllService()
    {
        return new ResponseEntity<>(service.getAllService(),HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponseDto> updateService( @PathVariable("id") Integer id,@RequestBody ServiceDto serviceDto)
    {
        return new ResponseEntity<>(service.updateService(id, serviceDto),HttpStatus.OK);
    }

}

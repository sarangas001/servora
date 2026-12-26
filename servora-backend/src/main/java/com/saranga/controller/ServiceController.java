package com.saranga.controller;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.service.impl.IServiceService;
import io.swagger.v3.oas.annotations.Operation;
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
    // <----------------> EVERYONE SIDE <----------------->
    @GetMapping("/{id}")
    @Operation(summary = "everyone get a active service", description = "Publicly anyone can see a service details")
    public ResponseEntity<ServiceResponseDto> getActiveService(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getActiveService(id),HttpStatus.OK);
    }

    @GetMapping("/get-all")
    @Operation(summary = "everyone get all active service", description = "Publicly anyone can see the all services")
    public ResponseEntity<List<ServiceResponseDto>> getAllActiveService()
    {
        return new ResponseEntity<>(service.getAllActiveService(),HttpStatus.OK);
    }

    // <----------------> ADMIN SIDE <----------------->
    @PostMapping("/admin/add")
    @Operation(summary = "admin create the services", description = "admin create the services")
    public ResponseEntity<ServiceResponseDto> createService(@RequestBody ServiceDto serviceDto)
    {
        return new ResponseEntity<>(service.createService(serviceDto),HttpStatus.CREATED);
    }

    @GetMapping("/admin/{id}")
    @Operation(summary = "admin get a a service", description = "admin can see a services")
    public ResponseEntity<ServiceResponseDto> getService(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getService(id),HttpStatus.OK);
    }

    @GetMapping("/admin/get-all")
    @Operation(summary = "admin get all any service", description = "admin can see the any all services")
    public ResponseEntity<List<ServiceResponseDto>> getAllService()
    {
        return new ResponseEntity<>(service.getAllService(),HttpStatus.OK);
    }

    @PatchMapping("/admin/{id}/{status}")
    @Operation(summary = "admin change active or inactive service", description = "admin change active or inactive service")
    public ResponseEntity<ServiceResponseDto> updateService(@PathVariable("id") Integer id, @PathVariable("status") String status)
    {
        return new ResponseEntity<>(service.updateStatus(id,status),HttpStatus.OK);
    }

    @PutMapping("/admin/{id}")
    @Operation(summary = "admin update the services", description = "admin update the services")
    public ResponseEntity<ServiceResponseDto> updateService( @PathVariable("id") Integer id,@RequestBody ServiceDto serviceDto)
    {
        return new ResponseEntity<>(service.updateService(id, serviceDto),HttpStatus.OK);
    }

}

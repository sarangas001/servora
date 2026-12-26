package com.saranga.controller;

import com.saranga.entity.ServiceCategory;
import com.saranga.service.impl.IServiceCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class ServiceCategoryController {

    private final IServiceCategoryService service;

    public ServiceCategoryController(IServiceCategoryService service) {
        this.service = service;
    }

    // <-----------------> PUBLICLY <------------------>
    @GetMapping("/get/{id}")
    @Operation(summary = "everyone get service category", description = "everyone get service category")
    public ResponseEntity<ServiceCategory> getCategory(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getCategory(id), HttpStatus.OK);
    }
    @GetMapping("/get-all")
    @Operation(summary = "everyone get all service category", description = "everyone all get service category")
    public ResponseEntity<List<ServiceCategory>> getAllCategories()
    {
        return new ResponseEntity<>(service.getAllCategory(), HttpStatus.OK);
    }

    // <-----------------> ADMIN <------------------>
    @PostMapping("/admin/add")
    @Operation(summary = "admin add service category", description = "admin add service category")
    public ResponseEntity<String> addCategory(@RequestBody ServiceCategory serviceCategory)
    {
        return new ResponseEntity<>(service.addCategory(serviceCategory), HttpStatus.CREATED);
    }

    @PatchMapping("/admin/update/{id}")
    @Operation(summary = "admin update service category", description = "admin update service category")
    public ResponseEntity<ServiceCategory> updateCategory(@RequestBody ServiceCategory serviceCategory)
    {
        return new ResponseEntity<>(service.updateCategory(serviceCategory), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/admin/{id}")
    @Operation(summary = "admin delete service category", description = "admin delete(inactive) service category")
    public ResponseEntity<String> deleteCategory(@PathVariable Integer id)
    {
        return new ResponseEntity<>(service.deleteCategory(id), HttpStatus.ACCEPTED);
    }

}

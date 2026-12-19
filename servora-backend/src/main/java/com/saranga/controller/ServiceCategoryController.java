package com.saranga.controller;

import com.saranga.entity.ServiceCategory;
import com.saranga.service.impl.IServiceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class ServiceCategoryController {
    @Autowired
    private IServiceCategoryService service;


    @PostMapping("/add")
    public ResponseEntity<String> addCategory(@RequestBody ServiceCategory serviceCategory)
    {
        return new ResponseEntity<>(service.addCategory(serviceCategory), HttpStatus.CREATED);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ServiceCategory> getCategory(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getCategory(id), HttpStatus.OK);
    }

    @GetMapping("/get-all")
    public ResponseEntity<List<ServiceCategory>> getAllCategories()
    {
        return new ResponseEntity<>(service.getAllCategory(), HttpStatus.OK);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<ServiceCategory> updateCategory(@RequestBody ServiceCategory serviceCategory)
    {
        return new ResponseEntity<>(service.updateCategory(serviceCategory), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Integer id)
    {
        return new ResponseEntity<>(service.deleteCategory(id), HttpStatus.ACCEPTED);
    }

}

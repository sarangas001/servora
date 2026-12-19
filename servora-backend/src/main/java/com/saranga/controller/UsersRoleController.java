package com.saranga.controller;

import com.saranga.entity.UsersRole;
import com.saranga.service.impl.IUsersRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/role")
public class UsersRoleController {
    private final IUsersRoleService service;

    public UsersRoleController(IUsersRoleService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<UsersRole> addUsersRole(@RequestBody UsersRole usersRole)
    {
        return new ResponseEntity<>(service.addUsersRole(usersRole), HttpStatus.CREATED);
    }
}

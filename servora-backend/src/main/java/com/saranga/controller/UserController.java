package com.saranga.controller;

import com.saranga.dto.usersDto.GetUserResponseDto;
import com.saranga.service.IUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController
{

    private final IUserService service;

    public UserController(IUserService service) {
        this.service = service;
    }

    @GetMapping("/me/{id}")
    public ResponseEntity<GetUserResponseDto> getUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getUser(id), HttpStatus.OK);
    }


}

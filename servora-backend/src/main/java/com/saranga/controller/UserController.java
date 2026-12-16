package com.saranga.controller;

import com.saranga.dto.usersDto.GetUserResponseDto;
import com.saranga.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User controller", description = "Managing the Users APIs")
public class UserController
{

    private final IUserService service;

    public UserController(IUserService service) {
        this.service = service;
    }

    @GetMapping("/me/{id}")
    @Operation(summary = "Get User", description = "Get users to a system")
    public ResponseEntity<GetUserResponseDto> getUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getUser(id), HttpStatus.OK);
    }

    @PostMapping("/profile/{id}")
    public ResponseEntity<GetUserResponseDto> uploadProfileImage(@PathVariable("id") Integer id, @RequestPart MultipartFile image)
    {
        return new ResponseEntity<>(service.uploadProfileImage(id, image), HttpStatus.CREATED);
    }

    @PutMapping("/me")
    public ResponseEntity<GetUserResponseDto> updateUser(@RequestPart GetUserResponseDto user, @RequestPart MultipartFile image)
    {
        return new ResponseEntity<>(service.updateUser(user, image), HttpStatus.CREATED);
    }

    @PatchMapping("/active/{id}")
    public ResponseEntity<String> updateUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.activeTheUser(id), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/in-active/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.inActiveTheUser(id), HttpStatus.OK);
    }


}

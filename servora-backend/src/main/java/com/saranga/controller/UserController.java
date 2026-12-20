package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.usersDto.GetUserResponseDto;
import com.saranga.service.impl.IBookingService;
import com.saranga.service.impl.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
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
    private final IBookingService bookingService;

    public UserController(IUserService service, IBookingService bookingService) {
        this.service = service;
        this.bookingService = bookingService;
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
    public ResponseEntity<GetUserResponseDto> updateUser(@RequestBody GetUserResponseDto user)
    {
        return new ResponseEntity<>(service.updateUser(user), HttpStatus.CREATED);
    }

    @PatchMapping("/active/{id}")
    public ResponseEntity<String> activeUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.activeTheUser(id), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/in-active/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.inActiveTheUser(id), HttpStatus.OK);
    }

    @GetMapping("/bookings")
    public ResponseEntity<PageResponseDto<BookingResponseDto>> getMyBookings(@RequestParam("pageNo") Integer pageNo, @RequestParam("size") Integer size)
    {
        return new ResponseEntity<>(bookingService.getMyBookings(pageNo, size), HttpStatus.OK);
    }

}

package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.usersDto.*;
import com.saranga.service.impl.IBookingService;
import com.saranga.service.impl.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

    // <-------------> PUBLICLY <------------->
    @GetMapping("/get/{id}")
    @Operation(summary = "Get users details", description = "Users click users profile pic or name then show the other a user details")
    public ResponseEntity<PublicUserDetailsDto> getDetailsUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getDetailsUser(id), HttpStatus.OK);
    }

    // <-------------> CUSTOMER, ADMIN, BUSINESS <------------->
    @GetMapping("/me/{id}")
    @Operation(summary = "Get User", description = "Get users to a system")
    public ResponseEntity<GetUserResponseDto> getUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getUser(id), HttpStatus.OK);
    }

    @PostMapping("/profile/{id}")
    @Operation(summary = "add Profile pic", description = "add profile picture to system")
    public ResponseEntity<ProfileImageResponseDto> uploadProfileImage(@PathVariable("id") Integer id, @RequestPart MultipartFile image)
    {
        return new ResponseEntity<>(service.uploadProfileImage(id, image), HttpStatus.CREATED);
    }

    @PutMapping("/me")
    @Operation(summary = "update users details", description = "Update users details")
    public ResponseEntity<UpdateUserDetailsDto> updateUser(@RequestBody @Valid UpdateUserDetailsDto user)
    {
        return new ResponseEntity<>(service.updateUser(user), HttpStatus.CREATED);
    }

    // <-------------> CUSTOMER <----------->
    @GetMapping("/bookings")
    @Operation(summary = "get all my bookings", description = "get all my bookings to give to frontend")
    public ResponseEntity<PageResponseDto<BookingResponseDto>> getMyBookings(@RequestParam("pageNo") Integer pageNo, @RequestParam("size") Integer size)
    {
        return new ResponseEntity<>(bookingService.getMyBookings(pageNo, size), HttpStatus.OK);
    }

    // <-------------> BUSINESS <----------->
    @GetMapping("/names")
    @Operation(summary = "get all the users", description = "Get users by their name to added to business as a branch")
    public ResponseEntity<PageResponseDto<SimpleUserDetailsDto>> getUsersByNames(@RequestParam("name") String name ,@RequestParam("pageNo") Integer pageNo, @RequestParam("size") Integer size)
    {
        return new ResponseEntity<>(service.getUsersByNames(name, pageNo, size), HttpStatus.OK);
    }

    // <-------------> ADMIN <------------->
    @PatchMapping("/admin/active/{id}")
    @Operation(summary = "activate users", description = "Only admin side - can activate the users")
    public ResponseEntity<String> activeUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.activeTheUser(id), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/in-active/{id}")
    @Operation(summary = "Delete User", description = "in-activate the user, users business and branches")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.inActiveTheUser(id), HttpStatus.OK);
    }

}

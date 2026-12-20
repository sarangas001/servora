package com.saranga.controller;

import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.bookingDtos.RescheduleBookingRequestDto;
import com.saranga.service.impl.IBookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/booking")
public class BookingController {
    private final IBookingService service;

    public BookingController(IBookingService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<BookingResponseDto> createBooking(@RequestBody BookingRequestDto bookingDto)
    {
        return new ResponseEntity<>(service.createBooking(bookingDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDto> getBooking(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getBooking(id), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<String> changeTheBookingStatus(@PathVariable("id") Integer id, @RequestParam("status") String status)
    {
        return new ResponseEntity<>(service.changeStatus(id, status), HttpStatus.CREATED);
    }

    @PutMapping("/reschedule")
    public ResponseEntity<String> rescheduleTheBookings(@RequestBody RescheduleBookingRequestDto requestDto)
    {
        return new ResponseEntity<>(service.resheduleBookings(requestDto), HttpStatus.CREATED);
    }

}

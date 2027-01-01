package com.saranga.controller;

import com.saranga.dto.PageResponseDto;
import com.saranga.dto.bookingDtos.BookingNormalDto;
import com.saranga.dto.bookingDtos.BookingRequestDto;
import com.saranga.dto.bookingDtos.BookingRescheduleDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.paymentDto.PaymentResponseDto;
import com.saranga.enums.BookingStatus;
import com.saranga.service.impl.IBookingService;
import com.saranga.service.impl.IPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class BookingController {
    private final IBookingService service;
    private final IPaymentService paymentService;

    public BookingController(IBookingService service, IPaymentService paymentService) {
        this.service = service;
        this.paymentService = paymentService;
    }
    // <------------> BOOKING <------------->
    // <------------> Customer <------------->
    @PostMapping("/customer/add")
    @Operation(summary = "Customer request the booking", description = "1 Step , Customer request the booking to business")
    public ResponseEntity<String> addRequestBooking(@RequestBody @Valid BookingRequestDto dto)
    {
        return new ResponseEntity<>(service.requestTheBooking(dto), HttpStatus.OK);
    }

    // <------------> BUSINESS <------------->
    @PatchMapping("/business/{id}")
    @Operation(summary = "Business accepted or rejected the booking", description = "2 Step , Business accepted or rejected the booking")
    public ResponseEntity<String> changeStatusBooking( @PathVariable("id") Integer id,@RequestParam("status") BookingStatus status)
    {
        return new ResponseEntity<>(service.changeStatusBooking(id,status), HttpStatus.OK);
    }

    @GetMapping("/business/{branchId}")
    @Operation(summary = "Businesses can see their bookings", description = "Business has endpoint to list or open its bookings")
    public ResponseEntity<PageResponseDto<BookingNormalDto>>  getAllBookings(
            @PathVariable("branchId") Integer branchId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") @Min(0) Integer pageNo,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) Integer size
    )
    {
        return new ResponseEntity<>(service.getBusinessAllBookings(branchId, status, date, pageNo, size), HttpStatus.OK);
    }

    // <------------> Customer <------------->
    @PostMapping("/customer/pay/{bookingId}")
    @Operation(summary = "Customer need to pay completed booking", description = "3 Step , Customer need to pay completed booking")
    public ResponseEntity<PaymentResponseDto> paymentBooking(@PathVariable("bookingId") Integer bookingId)
    {
        return new ResponseEntity<>(paymentService.paymentBooking(bookingId), HttpStatus.OK);
    }

    // <------------> Customer <------------->
    @GetMapping("/customer/get-all")
    @Operation(summary = "Customer get all he booking", description = "Customer can see all the bookings")
    public ResponseEntity<List<BookingNormalDto>> getAllBookingForCustomer()
    {
        return new ResponseEntity<>(service.getCustomerOwnBookings(), HttpStatus.OK);
    }

    @GetMapping("/customer/get/{id}")
    @Operation(summary = "Customer get a booking", description = "Customer can see a booking, frontend can edit bookings only a BookingStatus = REQUESTED")
    public ResponseEntity<BookingResponseDto> getBookingDetailsForCustomer(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getOwnBookingDetails(id), HttpStatus.OK);
    }

    @PatchMapping("/customer/{id}/cancel")
    @Operation(summary = "Cancel the booking", description = "Cancel the booking")
    public ResponseEntity<String> cancelBooking(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.cancelBooking(id), HttpStatus.OK);
    }

    @PatchMapping("/customer/{id}/reschedule")
    @Operation(summary = "Reschedule the booking", description = "Customer reschedule the booking")
    public ResponseEntity<String> rescheduleBooking(@PathVariable("id") Integer id, @RequestBody @Valid BookingRescheduleDto dto)
    {
        return new ResponseEntity<>(service.rescheduleBooking(id,dto), HttpStatus.OK);
    }

}

package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.paymentDto.PaymentDto;
import com.saranga.dto.paymentDto.PaymentResponseDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Booking;
import com.saranga.entity.Payment;
import com.saranga.enums.BookingStatus;
import com.saranga.enums.PaymentStatus;
import com.saranga.enums.Status;
import com.saranga.exception.ApiException;
import com.saranga.exception.BusinessException;
import com.saranga.repo.IBookingRepo;
import com.saranga.repo.IPaymentRepo;
import com.saranga.service.impl.IPaymentService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService implements IPaymentService {

    private final IPaymentRepo repo;
    private final IBookingRepo bookingRepo;

    public PaymentService(IPaymentRepo repo, IBookingRepo bookingRepo) {
        this.repo = repo;
        this.bookingRepo = bookingRepo;
    }

    @Override
    @Transactional
    public PaymentResponseDto paymentBooking(Integer bookingId) {

        Booking booking = bookingRepo.getReferenceById(bookingId);

        // Check the booking customer
        if (!booking.getCustomer().getId().equals(UserUtils.getUser().getId()))
        {
            throw ApiException.notFound("Authorization pricing");
        }

        BookingResponseDto bookingDto = bookingRepo.findDetailsById(bookingId).orElseThrow(() -> BusinessException.notFoundException("Booking not found" + bookingId));
        List<ServiceResponseDto> serviceList = bookingRepo.findServiceDtoById(bookingId);

        if (!bookingRepo.existsByIdAndStatus(bookingId, BookingStatus.COMPLETED))
        {
            throw ApiException.conflict("Booking is not completed yet");
        }

        // Check whether its already paid or not
        if (!repo.existsByBooking_Id(bookingId)) {
            throw ApiException.conflict("Payment is already paid");
        }

        Payment payment = new Payment(bookingDto.getTotalPrice(), PaymentStatus.PAID, LocalDateTime.now(), booking);
        Payment savedPay = repo.save(payment);

        return new PaymentResponseDto(savedPay.getId(), savedPay.getAmount(), savedPay.getStatus(), savedPay.getPaidAt(),
                bookingDto.getId(), bookingDto.getReference(), bookingDto.getDate(), bookingDto.getTotalPrice(),
                bookingDto.getBusinessId(), bookingDto.getBusinessName(), bookingDto.getBranchId(),
                bookingDto.getBranchName(), serviceList);
    }
}

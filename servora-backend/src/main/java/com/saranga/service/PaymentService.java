package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.bookingDtos.BookingResponseDto;
import com.saranga.dto.paymentDto.PaymentDto;
import com.saranga.dto.paymentDto.PaymentResponseDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Booking;
import com.saranga.entity.Payment;
import com.saranga.enums.BookingStatus;
import com.saranga.exception.ApiException;
import com.saranga.exception.BusinessException;
import com.saranga.repo.IBookingRepo;
import com.saranga.repo.IPaymentRepo;
import com.saranga.service.impl.IPaymentService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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
    public PaymentResponseDto paymentBooking(PaymentDto dto) {

        Booking booking = bookingRepo.getReferenceById(dto.bookingId());

        BookingResponseDto bookingDto = bookingRepo.findDetailsById(dto.bookingId()).orElseThrow(() -> BusinessException.notFoundException("Booking not found" + dto.bookingId()));
        List<ServiceResponseDto> serviceList = bookingRepo.findServiceDtoById(dto.bookingId());

        if (!bookingRepo.existsByIdAndStatus(dto.bookingId(), BookingStatus.COMPLETED))
        {
            throw new ApiException(HttpStatus.CONFLICT, "Booking is not completed yet");
        }

        Payment payment = new Payment(dto.amount(), dto.status(), dto.paidAt(), booking);
        Payment savedPay = repo.save(payment);

        return new PaymentResponseDto(savedPay.getId(), savedPay.getAmount(), savedPay.getStatus(), savedPay.getPaidAt(),
                bookingDto.getId(), bookingDto.getReference(), bookingDto.getDate(), bookingDto.getTotalPrice(),
                bookingDto.getBusinessId(), bookingDto.getBusinessName(), bookingDto.getBranchId(),
                bookingDto.getBranchName(), serviceList);
    }
}

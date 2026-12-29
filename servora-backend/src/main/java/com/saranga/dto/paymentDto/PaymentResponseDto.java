package com.saranga.dto.paymentDto;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Booking;
import com.saranga.enums.PaymentStatus;
import com.saranga.enums.Status;
import jakarta.persistence.OneToOne;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PaymentResponseDto
        (
                Integer id,
                Double amount,
                PaymentStatus status,
                LocalDateTime paidAt,
                Integer bookingId,
                String refernce,
                LocalDate date,
                Double totalPrice,
                Integer businessId,
                String businessName,
                Integer branchId,
                String branchName,
                List<ServiceResponseDto> serviceList
        )
{
}

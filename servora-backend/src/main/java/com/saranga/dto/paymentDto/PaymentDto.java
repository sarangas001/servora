package com.saranga.dto.paymentDto;

import com.saranga.enums.Status;

import java.time.LocalDateTime;

public record PaymentDto
        (Integer id,
         Double amount,
         Status status,
         LocalDateTime paidAt,
         Integer bookingId)
{
}

package com.saranga.dto.bookingDtos;

import com.saranga.enums.BookingStatus;

import java.time.LocalDate;

public record BookingNormalDto
        (Integer id,
         String reference,
         BookingStatus status,
         LocalDate date,
         Double totalPrice,
         Integer businessId,
         String businessName,
         Integer branchId,
         String branchName
         )
{
}

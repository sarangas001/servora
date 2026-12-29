package com.saranga.service.impl;


import com.saranga.dto.paymentDto.PaymentResponseDto;

public interface IPaymentService {
    PaymentResponseDto paymentBooking(Integer bookingId);
}

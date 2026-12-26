package com.saranga.service.impl;

import com.saranga.dto.paymentDto.PaymentDto;
import com.saranga.dto.paymentDto.PaymentResponseDto;

public interface IPaymentService {
    PaymentResponseDto paymentBooking(PaymentDto dto);
}

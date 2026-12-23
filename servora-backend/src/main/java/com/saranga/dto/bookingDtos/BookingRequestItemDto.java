package com.saranga.dto.bookingDtos;

import com.saranga.entity.User;

public record BookingRequestItemDto(
        Integer ServiceId,
        Integer employeeId
) {
}

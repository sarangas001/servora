package com.saranga.dto.bookingDtos;

public record BookingResponseItemDto (
        Integer id, Integer serviceId, String serviceName,
        Double price, Integer employeeId, Integer employeeName
) {
}

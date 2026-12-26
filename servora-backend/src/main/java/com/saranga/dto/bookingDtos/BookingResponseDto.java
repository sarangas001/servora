package com.saranga.dto.bookingDtos;

import com.saranga.dto.serviceDto.ServiceDto;
import com.saranga.dto.serviceDto.ServiceResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BookingResponseDto {

    private Integer id;
    private String reference;
    private Integer businessId;
    private String businessName;
    private Integer branchId;
    private String branchName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String specialNote;
    private Double totalPrice;
    private List<ServiceResponseDto> serviceList;

    public BookingResponseDto(Integer id, String reference, Integer businessId, String businessName, Integer branchId, String branchName, LocalDate date, LocalTime startTime, LocalTime endTime, String specialNote, Double totalPrice) {
        this.id = id;
        this.reference = reference;
        this.businessId = businessId;
        this.businessName = businessName;
        this.branchId = branchId;
        this.branchName = branchName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.specialNote = specialNote;
        this.totalPrice = totalPrice;
    }
}

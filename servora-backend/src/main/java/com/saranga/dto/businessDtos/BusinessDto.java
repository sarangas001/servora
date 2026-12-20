package com.saranga.dto.businessDtos;


import com.saranga.enums.Status;

public record BusinessDto(
        Integer id,String name, String description, String email, String address,
        String phoneNumber, String status
) {
}

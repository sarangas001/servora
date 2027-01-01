package com.saranga.dto.businessDtos;

import com.saranga.enums.Status;

public record OwnBusinessDto(
        Integer id,
        String name,
        String description,
        String email,
        String address,
        String phoneNumber,
        Status status
) {
}

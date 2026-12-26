package com.saranga.dto.businessDtos;

import com.saranga.dto.usersDto.SimpleUserDetailsDto;

public record BusinessDetailsDto
        (
                Integer id,
                String name,
                String description,
                SimpleUserDetailsDto user
        )
{
}

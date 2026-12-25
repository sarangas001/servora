package com.saranga.dto.businessDtos;

import com.saranga.enums.Status;

public record BusinessStatusDto
        (Integer id, String name, Status status)
{
}

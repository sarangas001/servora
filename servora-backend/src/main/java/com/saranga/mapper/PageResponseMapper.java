package com.saranga.mapper;

import com.saranga.dto.PageResponseDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PageResponseMapper<T> {
    public PageResponseDto<T> toPageResponse(List<T> content, Integer totalElement, Integer totalPages)
    {
        return new PageResponseDto<T>(content, totalElement, totalPages);
    }
}

package com.saranga.dto;

import java.util.List;

public record PageResponseDto<T> (List<T> content, Integer totalElements, Integer totalPages) {

}

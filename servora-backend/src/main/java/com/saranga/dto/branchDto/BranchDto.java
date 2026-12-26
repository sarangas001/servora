package com.saranga.dto.branchDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BranchDto(
        @NotNull Integer id,
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank String phoneNumber,
        @NotNull Integer businessId,
        @NotNull List<Integer> serviceIds
) {
}

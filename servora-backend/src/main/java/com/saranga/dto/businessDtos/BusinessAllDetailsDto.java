package com.saranga.dto.businessDtos;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BusinessAllDetailsDto {
    private Integer id;
    private String name;
    private String description;
    private String email;
    private String address;
    private String phoneNumber;
    @ToString.Exclude
    List<ServiceResponseDto> serviceResponseDto;

    public BusinessAllDetailsDto(Integer id,
                                 String name,
                                 String description,
                                 String email,
                                 String address,
                                 String phoneNumber)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.email = email;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }
}

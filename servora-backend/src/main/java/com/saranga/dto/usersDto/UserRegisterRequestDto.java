package com.saranga.dto.usersDto;

import java.time.LocalDate;
import java.util.Date;

public record UserRegisterRequestDto(String firstName, String lastName, String email, String password, String role,String phoneNumber, String dateOfBirth)
{
}

package com.saranga.dto.businessDtos;

import com.saranga.dto.usersDto.SimpleUserDetailsDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BusinessDetailsDto
{

        private Integer id;
        private String name;
        private String description;
        private SimpleUserDetailsDto user;

        public BusinessDetailsDto(
                Integer id,
                String name,
                String description,
                Integer userId, String userName,
                String profileImageName,
                String profileImageType,
                byte[] profileData
        ) {
                this.id = id;
                this.name = name;
                this.description = description;
                this.user = new SimpleUserDetailsDto(userId, userName, profileImageName, profileImageType, profileData);
        }
}

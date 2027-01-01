package com.saranga.dto.businessDtos;

import com.saranga.dto.branchDto.BranchServiceListDto;
import com.saranga.dto.usersDto.SimpleUserDetailsDto;
import com.saranga.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BusinessFullDetailsDto
{
    private Integer id;
    private String name;
    private String description;
    private String email;
    private String address;
    private String phoneNumber;
    private Status status;
    private SimpleUserDetailsDto user;
    private List<BranchServiceListDto> branchServiceList;

    public BusinessFullDetailsDto
            (Integer id,
             String name,
             String description,
             String email,
             String address,
             String phoneNumber,
             Status status,
             Integer userId,
             String userName,
             String profileImageName,
             String profileImageType,
             byte[] profileData
             ) {
        this.id = id ;
        this.name = name;
        this.description = description;
        this.email = email;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.user = new SimpleUserDetailsDto(userId, userName, profileImageName, profileImageType, profileData);
    }
}

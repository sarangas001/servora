package com.saranga.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private String firstName;
    private String lastName;
    @Column(unique = true, nullable = false)
    private String email;
    private String password;
    private String phoneNumber;
    private UserRole userRole;
    private String profileImageName;
    private String profileImageType;
    @Lob
    @Column(name = "profile_data", columnDefinition = "LONGBLOB")
    private byte[] profileData;
    private Status status;

    @JsonFormat(shape = JsonFormat.Shape.STRING , pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;
    @JsonFormat(shape = JsonFormat.Shape.STRING , pattern = "dd-MM-yyyy")
    private LocalDate created_at;
    @Column(nullable = false)
    private int tokenVersion;

    public User(String firstName, String lastName, String email, String password, String phoneNumber, UserRole userRole, Status status, LocalDate dateOfBirth, LocalDate created_at) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.userRole = userRole;
        this.status = status;
        this.dateOfBirth = dateOfBirth;
        this.created_at = created_at;
    }
}

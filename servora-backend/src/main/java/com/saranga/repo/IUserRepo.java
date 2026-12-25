package com.saranga.repo;

import com.saranga.dto.usersDto.PublicUserDetailsDto;
import com.saranga.entity.User;


import java.util.Optional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserRepo extends JpaRepository<User, Integer> {
    boolean existsByEmail(@NotBlank @Email String email);
    Optional<User> findByEmail(String email);

    @Query("select u.tokenVersion from User u where u.id =:id")
    Optional<Integer> findTokenVersion(@Param("id") Integer id);

    @Query(value = "SELECT new com.saranga.dto.usersDto.PublicUserDetailsDto(" +
            "u.id, u.firstName, u.lastName, u.email, u.profileImageName, u.dateOfBirth, u.profileImageType, u.profileData)"+
            " FROM User u WHERE u.id =:id")
    Optional<PublicUserDetailsDto> findOthersById(Integer id);
}

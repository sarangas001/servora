package com.saranga.repo;

import com.saranga.dto.businessDtos.*;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface IBusinessRepo extends JpaRepository<Business, Integer> {
    @Query(value = "SELECT new com.saranga.dto.businessDtos.BusinessDetailsDto( " +
            " b.id, b.name, b.description, u.id, CONCAT(u.firstName, ' ',  u.lastName) , u.profileImageName, u.profileImageType, u.profileData ) " +
            " FROM Business b JOIN b.user u WHERE b.status =:status")
    Page<BusinessDetailsDto> findByStatus(Status status, PageRequest pageable);

    @Query(value = "SELECT new com.saranga.dto.businessDtos.BusinessFullDetailsDto(" +
            " b.id, b.name, b.description, b.email, b.address, b.phoneNumber, b.status," +
            " u.id, CONCAT(u.firstName, ' ', u.lastName), u.profileImageName, u.profileImageType, u.profileData )" +
            " FROM Business b JOIN b.user u WHERE b.id =:id AND b.status =:status")
    Optional<BusinessFullDetailsDto> fetchActiveFullDetailsBusiness(Integer id, Status status);

    @Query(value = "SELECT new com.saranga.dto.businessDtos.BusinessFullDetailsDto(" +
            " b.id, b.name, b.description, b.email, b.address, b.phoneNumber, b.status," +
            " u.id, CONCAT(u.firstName, ' ', u.lastName), u.profileImageName, u.profileImageType, u.profileData )" +
            " FROM Business b JOIN b.user u WHERE b.id =:id AND u.id =:ownerId")
    Optional<BusinessFullDetailsDto> fetchOwnFullDetailsBusiness(Integer id, Integer ownerId);

    List<OwnBusinessDto> findAllByUser_Id(Integer userId);
    List<BusinessStatusDto> findAllByUser(User user);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Business b SET b.status =:status WHERE b.id =:id")
    void updateStatusById(Integer id, Status status);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Business b" +
            "        SET b.name = :#{#dto.name}," +
            "           b.description = :#{#dto.description}," +
            "           b.email = :#{#dto.email}," +
            "           b.address = :#{#dto.address}," +
            "           b.phoneNumber = :#{#dto.phoneNumber}" +
            "       WHERE b.id = :id")
    void updateBusinessDto(Integer id, BusinessDto dto);

    @Query(value = "SELECT u.id FROM Business b JOIN b.user u WHERE b.id =:id")
    Optional<Integer> fetchBusinessOwner(Integer id);


}

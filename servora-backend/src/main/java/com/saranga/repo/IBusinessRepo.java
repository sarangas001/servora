package com.saranga.repo;

import com.saranga.dto.businessDtos.BusinessAllDetailsDto;
import com.saranga.dto.businessDtos.BusinessDetailsDto;
import com.saranga.dto.businessDtos.BusinessStatusDto;
import com.saranga.dto.businessDtos.BusinessSummaryDto;
import com.saranga.entity.Business;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface IBusinessRepo extends JpaRepository<Business, Integer> {

    Page<BusinessSummaryDto> findByStatus(Status status, PageRequest pageable);
    List<BusinessStatusDto> findAllByUser(User user);
    @Modifying
    @Transactional
    @Query(value = "UPDATE Business b SET b.status= :status WHERE b.id= :id")
    void updateStatus(Integer id, Status status);

    @Query("SELECT new com.saranga.dto.businessDtos.BusinessDetailsDto(" +
            "b.id, b.name, b.description, b.email, b.address, b.phoneNumber, " +
            "u.id, CONCAT(u.firstName, ' ', u.lastName), u.profileImageName, u.profileImageType, u.profileData) " +
            "FROM Business b JOIN b.user u WHERE b.id = :id AND b.status = :status")
    Optional<BusinessDetailsDto> fetchByIdToBusinessDetailsDto(Integer id, Status status);

    @Query(
            value = "SELECT new com.saranga.dto.businessDtos.BusinessSummaryDto(" +
                    " b.id, b.name, b.description, b.status, b.address, b.createdAt) " +
                    " FROM Business b JOIN b.user u WHERE u.id =:id"
    )
    List<BusinessSummaryDto> fetchOwnAllBusinessByUserId(Integer id);

    @Query(
            value = "SELECT new com.saranga.dto.businessDtos.BusinessAllDetailsDto( " +
                    "b.id, b.name, b.description, b.email, b.address, b.phoneNumber) " +
                    "FROM Business b WHERE id =:id"
    )
    Optional<BusinessAllDetailsDto> fetchOwnBusinessById(Integer id);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Business b
        SET b.name = :#{#dto.name},
            b.description = :#{#dto.description},
            b.email = :#{#dto.email},
            b.address = :#{#dto.address},
            b.phoneNumber = :#{#dto.phoneNumber}
        WHERE b.id = :id
    """)
    void updateBusinessDetails(Integer id, BusinessAllDetailsDto dto);
}

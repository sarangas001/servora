package com.saranga.repo;

import com.saranga.dto.bookingDtos.BookingNormalDto;
import com.saranga.dto.bookingDtos.BookingResponseDto;

import com.saranga.dto.serviceDto.ServiceResponseDto;
import com.saranga.entity.Booking;
import com.saranga.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface IBookingRepo extends JpaRepository<Booking, Integer> {

    @Query(value = "SELECT new com.saranga.dto.bookingDtos.BookingNormalDto( " +
            "b.id, b.reference, b.status, b.date, b.totalPrice, bu.id, bu.name, br.id, br.name )" +
            " FROM Booking b JOIN  b.customer c JOIN b.branch br JOIN br.business bu " +
            " WHERE c.id =:userId")
    List<BookingNormalDto> findAllByUser(Integer userId);

    @Override
    @EntityGraph(attributePaths = { "branch"})
    Optional<Booking> findById(Integer id);

    @Query(value = "SELECT new com.saranga.dto.bookingDtos.BookingResponseDto ( " +
            " b.id, b.reference, bu.id, bu.name, br.id, br.name, b.date, b.startTime, b.endTime, b.specialNote, b.totalPrice ) " +
            " FROM Booking b JOIN b.branch br JOIN br.business bu " +
            " WHERE b.id =:id")
    Optional<BookingResponseDto> findDetailsById(Integer id);

    @Query(value = "SELECT new com.saranga.dto.serviceDto.ServiceResponseDto ( " +
            " s.id, s.name, s.description, s.price,s.duration, s.status, c.id, c.name )" +
            " FROM Booking b JOIN b.serviceList s JOIN s.serviceCategory c " +
            " WHERE b.id =:id ")
    List<ServiceResponseDto> findServiceDtoById(Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Booking b SET b.status =:status WHERE id =:id")
    void updateStatusById(Integer id, BookingStatus status);

    @Query(value = "SELECT COUNT(b) > 0 FROM Booking b " +
            " WHERE b.branch.id = :branchId AND b.date =:date " +
            " AND b.status IN :statuses " +
            " AND b.startTime < :newEnd AND b.endTime > :newStart " +
            " AND (:ignoreId IS NULL OR b.id <> :ignoreId)")
    boolean existsOverlap(Integer branchId, LocalDate date, LocalTime newStart, LocalTime newEnd, List<BookingStatus> statuses, Integer ignoreId);

    boolean existsByIdAndStatus(Integer integer, BookingStatus completed);

    @Query("SELECT new com.saranga.dto.bookingDtos.BookingNormalDto(" +
            "b.id, b.reference, b.status, b.date, b.totalPrice, bu.id, bu.name, br.id, br.name) " +
            "FROM Booking b JOIN b.branch br JOIN br.business bu " +
            "WHERE br.id = :branchId " +
            "AND (:status IS NULL OR b.status = :status) " +
            "AND (:date IS NULL OR b.date = :date)")
    Page<BookingNormalDto> findAllByBranch(Integer branchId, String status, LocalDate date, PageRequest pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findWithLockByIdAndCustomer_Id(Integer id, Integer customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findWithLockByIdAndBranch_Business_User_Id(Integer id, Integer ownerId);
}

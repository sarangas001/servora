package com.saranga.repo;

import com.saranga.entity.Booking;
import com.saranga.entity.User;
import jakarta.transaction.Transactional;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface IBookingRepo extends JpaRepository<Booking, Integer> {
    @EntityGraph(attributePaths = {"business", "branch"})
    Page<Booking> findAllByUser(User user, PageRequest pageable);

    @Override
    @EntityGraph(attributePaths = {"business", "branch"})
    Optional<Booking> findById(Integer id);

    @Transactional
    @Modifying
    @Query(value = "UPDATE Booking b SET date=:date, startTime=:startTime WHERE id =:id")
    void updateByIdToDateTime(Integer id, LocalDate date, LocalTime startTime);
}

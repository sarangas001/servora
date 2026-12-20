package com.saranga.repo;

import com.saranga.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IBookingItemRepo extends JpaRepository<BookingItem, Integer> {
}

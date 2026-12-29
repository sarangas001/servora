package com.saranga.repo;

import com.saranga.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IPaymentRepo extends JpaRepository<Payment, Integer> {
    boolean existsByBooking_Id(Integer bookingId);
}

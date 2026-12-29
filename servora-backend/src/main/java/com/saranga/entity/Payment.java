package com.saranga.entity;

import com.saranga.enums.PaymentStatus;
import com.saranga.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private Double amount;
    private PaymentStatus status;
    private LocalDateTime paidAt;
    @OneToOne
    private Booking booking;

    public Payment(Double amount, PaymentStatus status, LocalDateTime paidAt, Booking booking) {
        this.amount = amount;
        this.status = status;
        this.paidAt = paidAt;
        this.booking = booking;
    }
}

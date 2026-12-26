package com.saranga.entity;

import com.saranga.enums.BookingStatus;
import com.saranga.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    @Column(unique = true)
    private String reference;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String specialNote;
    private LocalDateTime createdAt;
    private Double totalPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Branch branch;

    @ManyToMany
    @JoinTable(name = "booking_service",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "service_id"))
    private List<BService> serviceList;

    public Booking(String reference, BookingStatus status, LocalDate date, LocalTime startTime, LocalTime endTime, String specialNote, LocalDateTime createdAt, Double totalPrice, User customer, Branch branch, List<BService> serviceList) {
        this.reference = reference;
        this.status = status;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.specialNote = specialNote;
        this.createdAt = createdAt;
        this.totalPrice = totalPrice;
        this.customer = customer;
        this.branch = branch;
        this.serviceList = serviceList;
    }
}


package com.saranga.entity;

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
    private Status status;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String specialNote;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @ToString.Exclude
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY)
    private Branch branch;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingItem> bookingItems;

    public Booking(String reference, Status status, LocalDate date, LocalTime startTime, LocalTime endTime, String specialNote, LocalDateTime createdAt, User user, Business business, Branch branch) {
        this.reference = reference;
        this.status = status;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.specialNote = specialNote;
        this.createdAt = createdAt;
        this.user = user;
        this.business = business;
        this.branch = branch;
    }
}


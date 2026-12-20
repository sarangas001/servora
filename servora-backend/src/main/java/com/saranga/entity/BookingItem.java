package com.saranga.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BookingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private Double price;
    @ManyToOne
    private Booking booking;
    @ManyToMany
    private BService service;

    public BookingItem(Double price, Booking booking, BService service) {
        this.price = price;
        this.booking = booking;
        this.service = service;
    }
}

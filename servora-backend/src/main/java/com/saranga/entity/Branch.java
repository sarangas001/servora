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
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private String name;
    private String address;
    private String phoneNumber;
    @ManyToOne
    private Business business;
    @ManyToMany
    private BService service;

    public Branch(String name, String address, String phoneNumber, Business business, BService service) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.business = business;
        this.service = service;
    }
}

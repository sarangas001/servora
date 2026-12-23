package com.saranga.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
    @ManyToOne(fetch = FetchType.LAZY)
    private Business business;
    @ManyToMany
    private List<BService> serviceList;

    public Branch(String name, String address, String phoneNumber, Business business, List<BService> serviceList) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.business = business;
        this.serviceList = serviceList;
    }
}

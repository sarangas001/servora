package com.saranga.entity;

import com.saranga.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BService {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private String name;
    private String description;
    private Double price;
    private LocalTime duration;
    private Status status;

    @ManyToMany
    private List<Business> businessList;

    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceCategory serviceCategory;

    public BService(String name, String description, Double price, LocalTime duration, Status status, ServiceCategory serviceCategory) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.status = status;
        this.serviceCategory = serviceCategory;
    }
}

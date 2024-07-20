package com.chendev.nearbite.model;

import com.chendev.nearbite.model.enums.CuisineType;
import lombok.Data;

import jakarta.persistence.*;

@Data
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
    private String address;
    private String phoneNumber;

    private double latitude;
    private double longitude;

    @Enumerated(EnumType.STRING)
    private CuisineType cuisineType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;
}
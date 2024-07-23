package com.chendev.nearbite.entity;

import com.chendev.nearbite.entity.enums.CuisineType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import jakarta.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "restaurants")
public class Restaurant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    private String address;

    @Column(length = 20)
    private String phoneNumber;

    private double latitude;
    private double longitude;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private CuisineType cuisineType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    @ToString.Exclude
    private User owner;
}
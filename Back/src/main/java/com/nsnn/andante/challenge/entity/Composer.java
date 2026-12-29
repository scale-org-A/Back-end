package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "composers")
@Data
public class Composer {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 255)
    private String name;
}

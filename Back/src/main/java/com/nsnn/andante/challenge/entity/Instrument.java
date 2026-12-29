package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "instruments")
@Data
public class Instrument {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
}

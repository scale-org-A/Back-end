package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "preferences")
public class Preference {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "type_id")
    private Integer typeId;

    @Column(name = "item_id")
    private Integer itemId;

    @Column
    private Integer score;
}

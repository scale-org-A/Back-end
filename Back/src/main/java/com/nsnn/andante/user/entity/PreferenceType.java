package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "preference_types")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 50)
    private String name;

}

package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity(name = "user_preference")
@Table(name = "preferences")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Preference implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private PreferenceType preferenceType;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @Column(name = "score", nullable = false)
    private int score;

}

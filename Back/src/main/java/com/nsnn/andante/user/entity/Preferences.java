package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "user_preferences")
@Table(name = "preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Preferences {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "type_id", nullable = false)
    private Integer typeId;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @Column(name = "score", nullable = false, columnDefinition = "INT DEFAULT 1")
    private Integer score;

    public Preferences(Long userId, Integer i, Integer item) {
        this.userId = userId;
        this.typeId = i;
        this.itemId = item;
        this.score = 1;
    }
}

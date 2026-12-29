package com.nsnn.andante.jindo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity(name="jindo_streak")
@Table(name="streaks")
@Data
public class Jindo {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id")
    private Long userId;

    @Column(name = "created_at")
    private LocalDateTime  createdAt;

}

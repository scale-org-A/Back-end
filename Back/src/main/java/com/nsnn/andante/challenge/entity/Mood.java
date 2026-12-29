package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "moods")
@Data
public class Mood {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(nullable = false, length = 255)
    private String type;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToMany(mappedBy = "moods", fetch = FetchType.LAZY)
    private List<Song> songs;

}

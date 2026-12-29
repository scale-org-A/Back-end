package com.nsnn.andante.ranking.entity;

import com.nsnn.andante.challenge.entity.Song;
import jakarta.persistence.*;
import lombok.*;

@Entity(name = "ranking_challenge")
@Table(name = "challenges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "challengers", nullable = false, columnDefinition = "INT DEFAULT 0")
    private int challengers;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", referencedColumnName = "id")
    private Song song;
}

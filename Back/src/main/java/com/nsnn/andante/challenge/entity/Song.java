package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "songs")
@Data
public class Song {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToMany(mappedBy = "song")
    private List<Challenge> challenges;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "composer_id")
    private Composer composer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id")
    private Instrument instrument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sheet_id")
    private Sheet sheet;

    private String title;
    private String nickname;

    @Column(name = "title_kr")
    private String titleKr;

    private String description;

    private String performer;

    private int runtime;

    private int level;

    private LocalDate createdAt;

    @Column(name = "audio_url")
    private String audioUrl;

    // song_moods 테이블을 매핑
    @ManyToMany
    @JoinTable(
            name = "song_moods",
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "mood_id")
    )
    private List<Mood> moods;
}

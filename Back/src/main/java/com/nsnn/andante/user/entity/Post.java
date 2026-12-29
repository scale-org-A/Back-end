package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity(name = "User Post")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "record_id")
//    private Record record;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "song_id")
//    private Song song;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "instrument_id")
//    private Instrument instrument;

    @Column(name = "similarity")
    private Float similarity;

    @Column(name = "video_url", nullable = false, length = 500)
    private String videoUrl;

    @Column(name = "poster_url", nullable = false, length = 500)
    private String posterUrl;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer likes = 0;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean visibility = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
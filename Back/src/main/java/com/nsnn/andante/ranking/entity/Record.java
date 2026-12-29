
package com.nsnn.andante.ranking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity(name = "ranking_records")
@Table(name = "records") // DB 테이블명 지정
@Getter
@NoArgsConstructor
public class Record {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // users 테이블과 관계 설정

    @ManyToOne
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge; // challenges 테이블과 관계 설정

//    @Column(name = "challenge_title?

//    @Column(name = "pitch_similarity", columnDefinition = "TEXT", nullable = false)
//    private String pitchSimilarity;
//
//    @Column(name = "tempo_similarity", columnDefinition = "TEXT", nullable = false)
//    private String tempoSimilarity;

    @Column(nullable = false)
    private Float similarity;

//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt = LocalDateTime.now();
//
//    @Column(name = "ai_feedback", columnDefinition = "TEXT")
//    private String aiFeedback;
}

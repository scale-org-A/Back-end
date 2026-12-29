package com.nsnn.andante.challenge.entity;

import com.nsnn.andante.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "records")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Record {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id")
    private Challenge challenge;

    private String challengeTitle;

    @Column(name = "pitch_similarities", columnDefinition = "TEXT")
    private String pitchSimilarities;

    @Column(name = "tempo_similarities", columnDefinition = "TEXT")
    private String tempoSimilarities;

    private Float similarity;

    private String aiFeedback;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}


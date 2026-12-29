package com.nsnn.andante.challenge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class UserChallengeLikeId {
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "challenge_Id")
    private Integer challengeId;
}

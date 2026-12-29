package com.nsnn.andante.challenge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "user_challenge_likes")
@Data
public class UserChallengeLike {
    @EmbeddedId
    private UserChallengeLikeId id;

    @Column(name = "is_active")
    private Boolean isActive;
}

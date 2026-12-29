package com.nsnn.andante.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowersId implements Serializable {
    @Column(name = "follower_id")
    private Long followerId;
    @Column(name = "followee_id")
    private Long followeeId;
}
package com.nsnn.andante.user.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPostLikeId implements Serializable {
    private Long userId;
    private Long postId;
}
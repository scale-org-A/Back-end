package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "Users PostLike")
@Getter
@Setter
@Table(name = "user_post_likes")
public class UserPostLike {

    @EmbeddedId
    private UserPostLikeId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @MapsId("postId")
    @JoinColumn(name = "post_id")
    private Post post;

    @Column( nullable = false)
    private boolean isLiked;
}
package com.nsnn.andante.post.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_post_likes")
@Getter
@Setter
@NoArgsConstructor
public class UserPostLike  {

    @EmbeddedId
    private UserPostLikeId id;

    @Column(nullable = false)
    private Boolean isLiked = false;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private PostUser user;

    @MapsId("postId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

}

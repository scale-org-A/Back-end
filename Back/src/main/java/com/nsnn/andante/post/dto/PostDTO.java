package com.nsnn.andante.post.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class PostDTO  {
    private Long postId;
    private Long postUserId;
    private String nickname;
    private String profileImage;
    private String title;

    private Integer composerId;
    private String composerName;

    private String videoUrl;
    private String posterUrl;
    private String content;
    private Float similarity;
    private Integer likes;
    private Integer commentsCount;

    private Set<Integer> moodIds;

    private Integer instrumentId;
    private String instrumentName;

    private Boolean isLiked;
    private Boolean isFollowing;

    private LocalDateTime createdAt;
}

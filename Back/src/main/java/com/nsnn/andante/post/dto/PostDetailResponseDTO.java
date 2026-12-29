package com.nsnn.andante.post.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class PostDetailResponseDTO {

    private Long postId;
    private Boolean isVisible;
    private Long postUserId;
    private String nickname;
    private String profileImage;
    private String title;
    private String composer;
    private String videoUrl;
    private String posterUrl;
    private String content;
    private Float similarity;
    private Integer likes;
    private LocalDateTime createdAt;
    private Integer commentsCount;
    private Boolean isLiked;
    private Boolean isFollowing;
    private Float mySimilarity;
    private String myProfileImage;
    private String myNickname;
    private PostDetailSongDTO song;

}

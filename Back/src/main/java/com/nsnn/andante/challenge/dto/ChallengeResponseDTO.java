package com.nsnn.andante.challenge.dto;

import lombok.Data;

@Data
public class ChallengeResponseDTO {
    private Integer challengeId;
    private String challengeTitle;
    private SongDTO song;
    private Integer likes;
    private String challengeImgUrl;
    private Boolean isLiked;
    private Float maxSimilarity;
}

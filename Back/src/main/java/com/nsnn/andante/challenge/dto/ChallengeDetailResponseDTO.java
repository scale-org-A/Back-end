package com.nsnn.andante.challenge.dto;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.Data;

import java.util.List;

@Data
public class ChallengeDetailResponseDTO {
    private Integer challengeId;
    private String challengeTitle;
    private String challengeDescription;
    private Integer challengers;
    private Integer likes;
    private Boolean isLiked;
    private String challengeImgUrl;
    private SongDetailDTO song;
    private List<BadgeDetailResponseDTO> badges;
    private List<RecordDTO> myRecords;
    private List<RecordDTO> wholeRecords;
}

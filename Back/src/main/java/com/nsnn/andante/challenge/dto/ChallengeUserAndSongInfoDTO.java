package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChallengeUserAndSongInfoDTO {
    private String nickname;
    private String songName;
}
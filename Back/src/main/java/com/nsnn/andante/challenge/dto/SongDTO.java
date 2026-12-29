package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.util.List;

@Data
public class SongDTO {
    private Integer songId;
    private String songTitle;
    private Integer composerId;
    private String composerName;
    private Integer instrumentId;
    private String instrumentName;
    private Integer level;
    private List<MoodDTO> moods;
}

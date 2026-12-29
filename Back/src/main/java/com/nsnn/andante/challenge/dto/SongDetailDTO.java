package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.util.List;

@Data
public class SongDetailDTO {
    private Integer songId;
    private String songTitle;
    private Integer composerId;
    private String composerName;
    private Integer sheetId;
    private String sheetTitle;
    private String sheetUrl;
    private Integer instrumentId;
    private String instrumentName;
    private String performer;
    private Integer level;
    private String audioUrl;
    private List<MoodDTO> moods;
    private Integer runtime;
}

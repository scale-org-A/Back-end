package com.nsnn.andante.post.dto;

import com.nsnn.andante.challenge.dto.MoodDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PostDetailSongDTO {

    private Integer songId;
    private String composer;
    private String title;
    private Integer runtime;
    private Integer level;
    private List<MoodDTO> moods;
    private String imageUrl;

}

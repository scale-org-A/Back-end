package com.nsnn.andante.jindo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;


@Data
@AllArgsConstructor
public class JindoStatisticsResponse {
    private String recordId;
    private String description;
    private int score;
}

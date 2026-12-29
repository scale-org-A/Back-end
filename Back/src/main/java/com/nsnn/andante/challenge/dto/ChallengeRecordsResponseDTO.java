package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ChallengeRecordsResponseDTO {

    private String nickName;
    private String songTitle;
    private List<ChallengeRecordChartDTO> records;
}

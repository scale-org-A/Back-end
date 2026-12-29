package com.nsnn.andante.ranking.dto.ResponseDTO;

import com.nsnn.andante.ranking.dto.ExpRankingDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserExpRankingResponseDTO {
    private ExpRankingDTO userExpRanking;
}

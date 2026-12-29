package com.nsnn.andante.ranking.dto.ResponseDTO;

import com.nsnn.andante.ranking.dto.ExpRankingDTO;
import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ExpRankingsResponseDTO {
    private List<ExpRankingDTO> rankings;
    private Integer currentPage;
    private Integer totalPages;
    private Long totalItems;
}
package com.nsnn.andante.ranking.dto.ResponseDTO;

import com.nsnn.andante.ranking.dto.SimilarityRankingDTO;
import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimilarityRankingsResponseDTO {
    private List<SimilarityRankingDTO> rankings;
    private Integer currentPage;
    private Integer totalPages;
    private Long totalItems;
}

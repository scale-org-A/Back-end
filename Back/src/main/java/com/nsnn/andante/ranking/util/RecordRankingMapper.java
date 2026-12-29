package com.nsnn.andante.ranking.util;

import com.nsnn.andante.ranking.dto.ResponseDTO.SimilarityRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.UserInfoDTO;
import com.nsnn.andante.ranking.dto.SimilarityRankingDTO;
import com.nsnn.andante.ranking.entity.Record;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class RecordRankingMapper {

    public static SimilarityRankingsResponseDTO toDto(Page<Record> rankings, Integer page, Integer size) {
        Long rankStart = (long) (page * size + 1);

        List<SimilarityRankingDTO> rankingList = IntStream.range(0, rankings.getContent().size())
                .mapToObj(i -> {
                    Record record = rankings.getContent().get(i);
                    return new SimilarityRankingDTO(
                            (rankStart + i),
                            record.getSimilarity(),
//                            record.getTempoSimilarity(),
//                            record.getTempoSimilarity(),
                            new UserInfoDTO(record.getUser().getId(),
                                    record.getUser().getNickname(),
                                    record.getUser().getImgUrl())
                    );
                })
                .collect(Collectors.toList());

        return new SimilarityRankingsResponseDTO(
                rankingList,
                rankings.getNumber(),
                rankings.getTotalPages(),
                rankings.getTotalElements()
        );
    }
}
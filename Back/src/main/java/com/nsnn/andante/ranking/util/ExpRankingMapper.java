package com.nsnn.andante.ranking.util;

import com.nsnn.andante.ranking.dto.ResponseDTO.ExpRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.UserInfoDTO;
import com.nsnn.andante.ranking.dto.ExpRankingDTO;
import com.nsnn.andante.ranking.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

public class ExpRankingMapper {

    public static ExpRankingsResponseDTO toDto(Page<User> rankings, Integer page, Integer size) {
        int rankStart = page * size + 1;
        List<ExpRankingDTO> rankingList = IntStream.range(0, rankings.getContent().size())
                .mapToObj(i -> {
                    User user = rankings.getContent().get(i);
                    return new ExpRankingDTO(
                            (long) (rankStart + i),
                            (int) user.getLevel(),
                            user.getExp(),
                            new UserInfoDTO((Long) user.getId(),
                                    user.getNickname(),
                                    user.getImgUrl())
                    );
                })
                .collect(Collectors.toList());

        return new ExpRankingsResponseDTO(
                rankingList,
                rankings.getNumber(),
                rankings.getTotalPages(),
                rankings.getTotalElements()
        );
    }
}

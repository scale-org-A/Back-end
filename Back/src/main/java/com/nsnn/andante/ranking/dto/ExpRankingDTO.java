package com.nsnn.andante.ranking.dto;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpRankingDTO {
    private Long rank;
    private Integer level;
    private Integer exp;
    private UserInfoDTO user;
}
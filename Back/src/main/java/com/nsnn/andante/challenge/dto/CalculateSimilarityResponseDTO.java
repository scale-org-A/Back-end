package com.nsnn.andante.challenge.dto;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.Data;

import java.util.List;

@Data
public class CalculateSimilarityResponseDTO {
    private String correlationId;
    private Long userId;
    private Integer challengeId;
    private Float[] pitchSimilarities;
    private Float[] tempoSimilarities;
    private Float result;
    private List<BadgeDetailResponseDTO> badges;
    private String videoUrl;
    private Long recordId;

    // 에러 처리를 위한 필드 추가
    private String error;           // 에러 메시지
    private String status;          // 상태 (success/error)
    private String errorCode;       // 에러 코드
}

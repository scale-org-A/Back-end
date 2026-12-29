package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecordDTO {
    private Long recordId;
    private Long userId;
    private String userName;
    private Float similarity;
    private LocalDateTime createdAt;
    private String aiFeedback;
}

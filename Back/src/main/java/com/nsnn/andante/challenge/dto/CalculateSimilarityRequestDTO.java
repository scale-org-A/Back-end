package com.nsnn.andante.challenge.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CalculateSimilarityRequestDTO {

    @Size(min = 1, max = 50)
    private String correlationId;

    @Size(min = 1, max = 500)
    private String videoUrl;
}

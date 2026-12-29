package com.nsnn.andante.post.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostUpdateRequestDTO {

    @Size(max = 200)
    private String content;
    private Boolean isVisible;
}

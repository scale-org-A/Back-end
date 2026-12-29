package com.nsnn.andante.post.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostCreateRequestDTO {

    private Long recordId;
    private Integer songId;
    private Integer instrumentId;
    private Float similarity;

    @Size(max = 500)
    private String videoUrl;

    @Size(max = 200)
    private String content;
    private boolean visibility;
}

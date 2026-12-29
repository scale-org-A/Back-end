package com.nsnn.andante.post.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateRequestDTO {

    @Size(max = 50)
    private String content;
    private Long parentId;
}

package com.nsnn.andante.post.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaginatedPostsResponseDTO {
    private Long nextCursor;
    private List<PostResponseDTO> posts;
    private Boolean hasMore;
}

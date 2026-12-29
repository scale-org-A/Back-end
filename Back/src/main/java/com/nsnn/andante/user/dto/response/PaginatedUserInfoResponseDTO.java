package com.nsnn.andante.user.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class PaginatedUserInfoResponseDTO {
    private Long maxId;
    private List<HeaderInfoResponseDTO> users;
    private Boolean hasMore;
    private Long totalCount;
}

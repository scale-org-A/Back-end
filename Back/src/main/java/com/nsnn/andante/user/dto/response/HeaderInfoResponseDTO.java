package com.nsnn.andante.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HeaderInfoResponseDTO {
    private Long id;
    private String nickname;
    private String imgURL;
}

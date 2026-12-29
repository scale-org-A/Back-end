package com.nsnn.andante.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyBadgeDTO {
    private Integer id;
    private String imgUrl;
    private String title;
}
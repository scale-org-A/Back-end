package com.nsnn.andante.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpDTO {
    private Long id;
    private Long userId;
    private Short exp;
    private String description;
    private String createdAt;
}

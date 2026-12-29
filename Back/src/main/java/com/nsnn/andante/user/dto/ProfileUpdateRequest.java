package com.nsnn.andante.user.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
@Nullable
public class ProfileUpdateRequest {
    // Getters and Setters

    @Size(min = 1, max = 20)
    private String nickname;

    @Size(min = 1, max = 500)
    private String image_path;
}

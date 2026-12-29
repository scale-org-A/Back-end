package com.nsnn.andante.user.dto.response;

import com.nsnn.andante.user.dto.LikedPostDTO;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLikedPostsResponseDTO {
    private List<LikedPostDTO> likedPosts;
}
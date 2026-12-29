package com.nsnn.andante.post.repository;

import com.nsnn.andante.post.dto.PostResponseDTO;
import com.nsnn.andante.post.entity.UserPostLike;
import com.nsnn.andante.post.entity.UserPostLikeId;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserPostLikeRepository extends JpaRepository<UserPostLike, UserPostLikeId> {

    boolean existsByUserIdAndPostIdAndIsLikedTrue(Long userId, Long postId);

    int countByUserIdAndIsLikedTrue(Long userId);

    @Query("""
    SELECT new com.nsnn.andante.post.dto.PostResponseDTO(
        p.id,
        p.likes,
        CAST((SELECT COUNT(c.id) FROM Comment c WHERE c.post.id = p.id) AS long),
        p.posterUrl
    )
    FROM UserPostLike upl
    JOIN upl.post p
    WHERE upl.user.id = :userId
      AND upl.isLiked = true
      AND p.visibility = true
      AND p.user.id <> :userId
      AND (:cursor IS NULL OR p.createdAt < :cursor)
    ORDER BY p.createdAt DESC
""")
    List<PostResponseDTO> findLikedPostsByUserIdAndCursor(
            @Param("userId") Long userId,
            @Param("cursor") Long cursor,
            Pageable pageable);
}

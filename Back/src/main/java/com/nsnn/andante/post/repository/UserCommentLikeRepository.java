package com.nsnn.andante.post.repository;

import com.nsnn.andante.post.entity.UserCommentLike;
import com.nsnn.andante.post.entity.UserCommentLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCommentLikeRepository extends JpaRepository<UserCommentLike, UserCommentLikeId> {

    int countByCommentIdAndIsLikedTrue(Long commentId);
    boolean existsById(UserCommentLikeId id);
    boolean existsByUserIdAndCommentIdAndIsLikedTrue(Long userId, Long commentId);

}

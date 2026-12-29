package com.nsnn.andante.user.repository;

import com.nsnn.andante.user.entity.Post;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("UserPost")
public interface PostRepository extends JpaRepository<Post, Long> {
    // ✅ 특정 사용자가 작성한 게시물의 총 좋아요 수 조회
    @Query("SELECT COALESCE(SUM(p.likes), 0) FROM Post p WHERE p.user.id = :userId")
    int getTotalLikesByUserId(Long userId);
}

package com.nsnn.andante.post.repository;

import com.nsnn.andante.user.entity.Preference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PreferenceRepository extends JpaRepository<Preference, Long> {

    List<Preference> findByUserIdOrderByScoreDesc(Long userId);

    @Modifying
    @Query(value = """
    INSERT INTO preferences (user_id, type_id, item_id, score) 
    VALUES (:userId, :typeId, :itemId, 1)
    ON DUPLICATE KEY UPDATE score = score + 1
    """, nativeQuery = true)
    void upsertPreference(@Param("userId") Long userId, @Param("typeId") Integer typeId, @Param("itemId") Integer itemId);
}

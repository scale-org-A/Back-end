package com.nsnn.andante.post.service.moduleService;

import com.nsnn.andante.post.entity.Post;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class PostBadgeService {

    private static final int SIMILARITY_70_BADGE = 1;
    private static final int SIMILARITY_80_BADGE = 2;
    private static final int SIMILARITY_90_BADGE = 3;

    private List<Integer> getSimilarityBadges(Post post) {
        if (post.getSimilarity() == null) return List.of();
        List<Integer> badges = new ArrayList<>();
        if (post.getSimilarity() >= 90) badges.add(SIMILARITY_90_BADGE);
        if (post.getSimilarity() >= 80) badges.add(SIMILARITY_80_BADGE);
        if (post.getSimilarity() >= 70) badges.add(SIMILARITY_70_BADGE);
        return badges;
    }

    public List<Integer> calculatePostBadges(Post post) {
        List<Integer> badges = new ArrayList<>();
        badges.addAll(getSimilarityBadges(post));
        return badges;
    }
}

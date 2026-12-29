package com.nsnn.andante.post.service.moduleService;

import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PostExpService {

    private final PostRepository postRepository;

    private static final int DAILY_FIRST_POST_EXP = 300;
    private static final int SIMILARITY_70_EXP = 1500;
    private static final int SIMILARITY_80_EXP = 2000;
    private static final int SIMILARITY_90_EXP = 2500;

    private int getDailyFirstPostExp(Long userId) {
        return postRepository.existsByUserIdAndCreatedAtAfter(userId, LocalDate.now().atStartOfDay())
                ? 0 : DAILY_FIRST_POST_EXP;
    }

    private int getSimilarityExp(Post post) {
        if (post.getSimilarity() == null) return 0;

        return post.getSimilarity() >= 90 ? SIMILARITY_90_EXP :
               post.getSimilarity() >= 80 ? SIMILARITY_80_EXP :
               post.getSimilarity() >= 70 ? SIMILARITY_70_EXP : 0;
    }

    public int calculatePostExp(Long userId, Post post) {
        int dailyExp = getDailyFirstPostExp(userId);
        int similarityExp = getSimilarityExp(post);
        int totalExp = dailyExp + similarityExp;

        return totalExp;
    }

}

package com.nsnn.andante.post.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PopularPostCachingService {

    private final PostRepository postRepository;
    private final RedisTemplate<String, String> redisStringTemplate;
    private final ObjectMapper objectMapper;

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void cachePopularPostsOnStartup() throws JsonProcessingException {
        cachePopularPosts();
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void cachePopularPostsDaily() throws JsonProcessingException {
        cachePopularPosts();
    }

    @Transactional
    public void cachePopularPosts() throws JsonProcessingException {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);

        // 무드별 인기 게시글
        List<Integer> allMoodIds = postRepository.findAllMoodIds();
        for (Integer moodId : allMoodIds) {
            // 최근 일주일동안 작성된 게시글을 좋아요 순으로 10개
            List<Post> postsByMood = postRepository.findTopPostsByMood(moodId, oneWeekAgo, PageRequest.of(0, 10));
            List<Long> postIds = postsByMood.stream().map(Post::getId).collect(Collectors.toList());
            String key = "popularPosts:mood:" + moodId;
            String jsonPostIds = objectMapper.writeValueAsString(postIds);
            redisStringTemplate.opsForValue().set(key, jsonPostIds);
        }

        // 작곡가별 인기 게시글
        List<Integer> allComposerIds = postRepository.findAllComposerIds();
        for (Integer composerId : allComposerIds) {
            List<Post> postsByComposer = postRepository.findTopPostsByComposer(composerId, oneWeekAgo, PageRequest.of(0, 10));
            List<Long> postIds = postsByComposer.stream().map(Post::getId).collect(Collectors.toList());
            String key = "popularPosts:composer:" + composerId;
            String jsonPostIds = objectMapper.writeValueAsString(postIds);
            redisStringTemplate.opsForValue().set(key, jsonPostIds);
        }

        // 악기별 인기 게시글
        List<Integer> allInstrumentIds = postRepository.findAllInstrumentIds();
        for (Integer instrumentId : allInstrumentIds) {
            List<Post> postsByInstrument = postRepository.findTopPostsByInstrument(instrumentId, oneWeekAgo, PageRequest.of(0, 10));
            List<Long> postIds = postsByInstrument.stream().map(Post::getId).collect(Collectors.toList());
            String key = "popularPosts:instrument:" + instrumentId;
            String jsonPostIds = objectMapper.writeValueAsString(postIds);
            redisStringTemplate.opsForValue().set(key, jsonPostIds);
        }

        // 전체 인기 게시글
        List<Post> popularPosts = postRepository.findTopPosts(oneWeekAgo, PageRequest.of(0, 10));
        List<Long> postIds = popularPosts.stream().map(Post::getId).collect(Collectors.toList());
        String key = "popularPosts:All";
        String jsonPostIds = objectMapper.writeValueAsString(postIds);
        redisStringTemplate.opsForValue().set(key, jsonPostIds);
    }
}

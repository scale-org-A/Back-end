package com.nsnn.andante.post.service.moduleService;

import com.nsnn.andante.post.entity.Streak;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.repository.StreakRepository;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.post.repository.PostUserRepository;
import com.nsnn.andante.user.exception.UserErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StreakService {

    private final StreakRepository streakRepository;
    private final PostUserRepository postUserRepository;

    @Transactional
    public void createStreak(Long userId, String activityType) {
        PostUser user = postUserRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        Streak streak = Streak.builder()
                .user(user)
                .createdAt(LocalDateTime.now())
                .activityType(activityType)
                .build();

        streakRepository.save(streak);
    }

}
